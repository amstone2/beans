package org.beans.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import org.beans.BeansAppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class BeansDataSource(db: BeansAppDatabase) {

    private val beans = db.beansQueries

    fun addBean(brand: String,
               product: String,
               roastLevel: String?
    ) {
        beans.insert(
            brand = brand,
            product = product,
            roastLevel = roastLevel,
        )
    }

    fun getaAllBeans() = beans.selectAll().asFlow().mapToList(Dispatchers.IO)

    fun updateBean(beanId: Long,
                   brand: String,
                   product: String,
                   roastLevel: String?
    ) {
        beans.update(
            beanId = beanId,
            brand = brand,
            product = product,
            roastLevel = roastLevel
        )
    }

    fun deleteBean(beanId: Long) =  beans.delete(beanId = beanId)

}