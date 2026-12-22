package hu.turanaplo.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TourDao {
    @Query("SELECT * FROM tours ORDER BY id DESC")
    fun observeTours(): Flow<List<Tour>>

    @Insert
    suspend fun insert(tour: Tour)

    @Update
    suspend fun update(tour: Tour)

    @Delete
    suspend fun delete(tour: Tour)
}
