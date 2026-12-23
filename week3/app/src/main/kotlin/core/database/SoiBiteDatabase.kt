package com.stateoftheapp.soibite.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.stateoftheapp.soibite.cart.data.CartDao
import com.stateoftheapp.soibite.cart.data.CartLine
import com.stateoftheapp.soibite.order.data.CustomerOrder
import com.stateoftheapp.soibite.order.data.OrderDao
import com.stateoftheapp.soibite.order.data.OrderLine

// The database of the app: its tables and its DAOs.
@Database(
    entities = [CartLine::class, CustomerOrder::class, OrderLine::class],
    version = 1,
)
abstract class SoiBiteDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao

    abstract fun orderDao(): OrderDao
}
