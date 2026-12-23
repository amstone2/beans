package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class RecipesDataSource(db: BeansAppDatabase) {

    private val recipes = db.recipesQueries

    fun addRecipe(purchaseId: Long,
                  grindSize: Double,
                  temperatureC: Double?,
                  gramsIn: Double?,
                  gramsOut: Double?,
                  seconds: Long?
    ) {
        recipes.insert(
            purchaseId = purchaseId,
            grindSize = grindSize,
            temperatureC = temperatureC,
            gramsIn = gramsIn,
            gramsOut = gramsOut,
            seconds = seconds,
        )
    }

    fun selectByPurchaseId(purchaseId: Long) =
        recipes.selectByPurchaseId(purchaseId).asFlow().mapToList(Dispatchers.IO)

    fun updateRecipe(recipeId: Long,
                     grindSize: Double,
                     temperatureC: Double?,
                     gramsIn: Double?,
                     gramsOut: Double?,
                     seconds: Long?
    ) {
        recipes.update(
            recipeId = recipeId,
            grindSize = grindSize,
            temperatureC = temperatureC,
            gramsIn = gramsIn,
            gramsOut = gramsOut,
            seconds = seconds,
        )
    }

    fun deleteRecipe(recipeId: Long) = recipes.delete(recipeId)
}
