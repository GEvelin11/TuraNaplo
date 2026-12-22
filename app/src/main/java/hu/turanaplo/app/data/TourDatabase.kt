package hu.turanaplo.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Tour::class], version = 1, exportSchema = false)
abstract class TourDatabase : RoomDatabase() {
    abstract fun tourDao(): TourDao

    companion object {
        @Volatile
        private var instance: TourDatabase? = null

        fun getInstance(context: Context): TourDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TourDatabase::class.java,
                    "tour_log.db"
                ).build().also { instance = it }
            }
    }
}
