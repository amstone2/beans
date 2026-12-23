package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class PurchasesDataSource(private val db: BeansAppDatabase) {

    private val beans = db.beansQueries
    private val purchases = db.purchasesQueries

    /**
     * Records a purchase. Reuses the bean if this brand and product already exist,
     * otherwise creates it. A non-null roast level replaces the one saved on the bean.
     */
    fun addPurchase(brand: String,
                    product: String,
                    roastLevel: String?,
                    purchasedDate: String,
                    roastedDate: String?,
                    rating: Long?
    ) {
        val cleanBrand = brand.trim()
        val cleanProduct = product.trim()

        db.transaction {
            val existing = beans.selectByBrandAndProduct(cleanBrand, cleanProduct).executeAsOneOrNull()
            if (existing == null) {
                beans.insert(brand = cleanBrand, product = cleanProduct, roastLevel = roastLevel)
            } else if (roastLevel != null) {
                beans.updateRoastLevel(roastLevel = roastLevel, beanId = existing.beanId)
            }

            purchases.insert(
                beanId = existing?.beanId
                    ?: beans.selectByBrandAndProduct(cleanBrand, cleanProduct).executeAsOne().beanId,
                purchasedDate = purchasedDate,
                roastedDate = roastedDate,
                rating = rating,
            )
        }
    }

    fun getAllPurchases() = purchases.selectAllWithBean().asFlow().mapToList(Dispatchers.IO)

    fun selectByBeanId(beanId: Long) = purchases.selectByBeanId(beanId).asFlow().mapToList(Dispatchers.IO)

    fun updateRating(purchaseId: Long, rating: Long?) {
        purchases.updateRating(rating = rating, purchaseId = purchaseId)
    }

    fun deletePurchase(purchaseId: Long) = purchases.delete(purchaseId)
}
