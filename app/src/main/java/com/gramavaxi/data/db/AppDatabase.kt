package com.gramavaxi.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gramavaxi.data.model.Animal
import com.gramavaxi.data.model.DiseaseReport
import com.gramavaxi.data.model.Farmer
import com.gramavaxi.data.model.VaccineRecord

@Database(
    entities = [Animal::class, VaccineRecord::class, DiseaseReport::class, Farmer::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun animalDao(): AnimalDao
    abstract fun vaccineDao(): VaccineDao
    abstract fun diseaseReportDao(): DiseaseReportDao
    abstract fun farmerDao(): FarmerDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grama_vaxi.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE animals ADD COLUMN ownerPhone TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS farmers (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, village TEXT NOT NULL, phone TEXT NOT NULL, password TEXT NOT NULL)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_farmers_phone ON farmers (phone)")
                db.execSQL("ALTER TABLE animals ADD COLUMN uniqueAnimalId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE animals ADD COLUMN farmerId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE animals SET uniqueAnimalId = 'GVX-' || id WHERE uniqueAnimalId = ''")
            }
        }
    }
}
