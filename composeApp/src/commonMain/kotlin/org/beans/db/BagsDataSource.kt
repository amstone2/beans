package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class BagsDataSource(private val db: BeansAppDatabase) {

    private val coffees = db.coffeesQueries
    private val bags = db.bagsQueries
    private val flavorNotes = db.flavorNotesQueries

    /**
     * Records a bag. Reuses the coffee if this roaster and name are already saved,
     * otherwise creates it. A new coffee from a known roaster keeps the roaster's saved spelling.
     * A non-null roast level replaces the one saved on the coffee. [notes] are added to its flavor notes.
     */
    fun addBag(
        roaster: String,
        name: String,
        roastLevel: String?,
        boughtDate: String,
        roastedDate: String?,
        rating: Long?,
        notes: List<String>
    ) {
        val cleanRoaster = roaster.trim()
        val cleanName = name.trim()

        db.transaction {
            val existing = coffees.selectByRoasterAndName(cleanRoaster, cleanName).executeAsOneOrNull()
            if (existing == null) {
                val savedRoaster = coffees.selectRoaster(cleanRoaster).executeAsOneOrNull() ?: cleanRoaster
                coffees.insert(roaster = savedRoaster, name = cleanName, roastLevel = roastLevel)
            } else if (roastLevel != null) {
                coffees.updateRoastLevel(roastLevel = roastLevel, coffeeId = existing.coffeeId)
            }

            val coffeeId = existing?.coffeeId
                ?: coffees.selectByRoasterAndName(cleanRoaster, cleanName).executeAsOne().coffeeId
            val savedNotes = flavorNotes.selectByCoffeeId(coffeeId).executeAsList()
            val newNotes = notes - savedNotes
            newNotes.forEach { flavorNotes.insert(coffeeId = coffeeId, flavor = it) }

            bags.insert(
                coffeeId = coffeeId,
                boughtDate = boughtDate,
                roastedDate = roastedDate,
                rating = rating,
            )
        }
    }

    /** One row per coffee, with how often it was bought, the latest date and the average rating. */
    fun getCoffeeSummaries() = bags.selectCoffeeSummaries().asFlow().mapToList(Dispatchers.IO)

    /** Every bag of one coffee, newest first. */
    fun selectByCoffeeId(coffeeId: Long) = bags.selectByCoffeeId(coffeeId).asFlow().mapToList(Dispatchers.IO)

    fun updateRating(bagId: Long, rating: Long?) {
        bags.updateRating(rating = rating, bagId = bagId)
    }

    /** Deletes a bag and its recipes. The coffee goes too when this was its only bag. */
    fun deleteBag(bagId: Long, coffeeId: Long) = db.transaction {
        bags.delete(bagId)
        coffees.deleteIfNoBags(coffeeId)
    }

    /** Deletes a coffee, which takes all its bags, recipes and flavor notes with it. */
    fun deleteAllBags(coffeeId: Long) {
        coffees.delete(coffeeId)
    }
}
