package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** The parts of a recipe that are typed in. Only the grind size is required. */
data class RecipeInput(
    val grindSize: Double,
    val temperatureC: Double?,
    val gramsIn: Double?,
    val gramsOut: Double?,
    val seconds: Long?
)

class RecipesDataSource(db: BeansAppDatabase) {

    private val recipes = db.recipesQueries

    fun addRecipe(purchaseId: Long, recipe: RecipeInput) {
        recipes.insert(
            purchaseId = purchaseId,
            grindSize = recipe.grindSize,
            temperatureC = recipe.temperatureC,
            gramsIn = recipe.gramsIn,
            gramsOut = recipe.gramsOut,
            seconds = recipe.seconds,
        )
    }

    /** Every recipe for one coffee, starting with the ones on its newest purchase. */
    fun selectByBeanId(beanId: Long) =
        recipes.selectByBeanId(beanId).asFlow().mapToList(Dispatchers.IO)

    fun updateRecipe(recipeId: Long, recipe: RecipeInput) {
        recipes.update(
            recipeId = recipeId,
            grindSize = recipe.grindSize,
            temperatureC = recipe.temperatureC,
            gramsIn = recipe.gramsIn,
            gramsOut = recipe.gramsOut,
            seconds = recipe.seconds,
        )
    }

    fun deleteRecipe(recipeId: Long) = recipes.delete(recipeId)
}
