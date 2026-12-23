package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class PurchasesDataSource(private val db: BeansAppDatabase) {

    private val beans = db.beansQueries
    private val purchases = db.purchasesQueries
    private val beanNotes = db.notesQueries

    /**
     * Records a purchase. Reuses the bean if this brand and product already exist,
     * otherwise creates it. A new coffee from a known roaster keeps the roaster's saved spelling.
     * A non-null roast level replaces the one saved on the bean. [notes] are added to the bean's own.
     */
    fun addPurchase(brand: String,
                    product: String,
                    roastLevel: String?,
                    purchasedDate: String,
                    roastedDate: String?,
                    rating: Long?,
                    notes: List<String>
    ) {
        val cleanBrand = brand.trim()
        val cleanProduct = product.trim()

        db.transaction {
            val existing = beans.selectByBrandAndProduct(cleanBrand, cleanProduct).executeAsOneOrNull()
            if (existing == null) {
                val savedBrand = beans.selectBrand(cleanBrand).executeAsOneOrNull() ?: cleanBrand
                beans.insert(brand = savedBrand, product = cleanProduct, roastLevel = roastLevel)
            } else if (roastLevel != null) {
                beans.updateRoastLevel(roastLevel = roastLevel, beanId = existing.beanId)
            }

            val beanId = existing?.beanId
                ?: beans.selectByBrandAndProduct(cleanBrand, cleanProduct).executeAsOne().beanId
            val newNotes = notes - beanNotes.selectByBeanId(beanId).executeAsList()
            newNotes.forEach { beanNotes.insert(beanId = beanId, tag = it) }

            purchases.insert(
                beanId = beanId,
                purchasedDate = purchasedDate,
                roastedDate = roastedDate,
                rating = rating,
            )
        }
    }

    /** One row per coffee, with how often it was bought, the latest date and the average rating. */
    fun getBeanSummaries() = purchases.selectBeanSummaries().asFlow().mapToList(Dispatchers.IO)

    /** Every purchase of one coffee, newest first. */
    fun selectByBeanId(beanId: Long) = purchases.selectByBeanId(beanId).asFlow().mapToList(Dispatchers.IO)

    fun updateRating(purchaseId: Long, rating: Long?) {
        purchases.updateRating(rating = rating, purchaseId = purchaseId)
    }

    /** Deletes a purchase and its recipes. The bean goes too when this was its only purchase. */
    fun deletePurchase(purchaseId: Long, beanId: Long) = db.transaction {
        purchases.delete(purchaseId)
        beans.deleteIfNeverPurchased(beanId)
    }

    /** Deletes a bean, which takes all its purchases, recipes and notes with it. */
    fun deleteAllPurchases(beanId: Long) {
        beans.delete(beanId)
    }
}
