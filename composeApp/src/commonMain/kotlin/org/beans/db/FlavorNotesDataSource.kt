package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class FlavorNotesDataSource(db: BeansAppDatabase) {

    private val notes = db.flavorNotesQueries

    fun addNote(coffeeId: Long,
                flavor: String
    ) {
        notes.insert(
            coffeeId = coffeeId,
            flavor = flavor,
        )
    }

    fun selectByCoffeeId(coffeeId: Long) = notes.selectByCoffeeId(coffeeId).asFlow().mapToList(Dispatchers.IO)

    fun deleteByFlavorNoteId(flavorNoteId: Long) =  notes.deleteByFlavorNoteId(flavorNoteId)

    fun deleteByCoffeeId(coffeeId: Long) =  notes.deleteByCoffeeId(coffeeId)
}