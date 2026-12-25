package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class CoffeesDataSource(db: BeansAppDatabase) {

    private val coffees = db.coffeesQueries

    fun addCoffee(roaster: String,
               name: String,
               roastLevel: String?
    ) {
        coffees.insert(
            roaster = roaster,
            name = name,
            roastLevel = roastLevel,
        )
    }

    fun getAllCoffees() = coffees.selectAll().asFlow().mapToList(Dispatchers.IO)

    fun updateCoffee(coffeeId: Long,
                   roaster: String,
                   name: String,
                   roastLevel: String?
    ) {
        coffees.update(
            coffeeId = coffeeId,
            roaster = roaster,
            name = name,
            roastLevel = roastLevel
        )
    }

    fun deleteCoffee(coffeeId: Long) =  coffees.delete(coffeeId = coffeeId)

}