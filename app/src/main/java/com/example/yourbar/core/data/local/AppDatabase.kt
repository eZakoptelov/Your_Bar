package com.example.yourbar.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.yourbar.cart.data.dao.CartDao
import com.example.yourbar.price.data.repository.PriceDao
import com.example.yourbar.price.data.PriceEntity
import com.example.yourbar.workprice.data.WorkPriceDao
import com.example.yourbar.workprice.data.WorkPriceEntity
import com.example.yourbar.cart.data.entity.CartEntity

@Database(
    entities = [WorkPriceEntity::class, PriceEntity::class, CartEntity::class],
    version = 15,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workPriceDao(): WorkPriceDao
    abstract fun priceDao(): PriceDao
    abstract fun cartDao(): CartDao

    companion object {
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE cart_items ADD COLUMN photoPathsJson TEXT NOT NULL DEFAULT '[]'"
                )
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cart_items ADD COLUMN isDripTrayAdded INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cart_items ADD COLUMN dripTrayWidthMm INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cart_items ADD COLUMN dripTrayDepthMm INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cart_items ADD COLUMN rinserCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE prices ADD COLUMN rinserPerPiece REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE cart_items ADD COLUMN dripTraysJson TEXT NOT NULL DEFAULT '[]'"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yourbar.db"
                )
                    .addMigrations(MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15)
                    .fallbackToDestructiveMigration(true)
                    .allowMainThreadQueries()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}