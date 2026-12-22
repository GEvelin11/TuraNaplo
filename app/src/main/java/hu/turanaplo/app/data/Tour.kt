package hu.turanaplo.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tours")
data class Tour(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val area: String,
    val distanceMeters: Long,
    val completed: Boolean = false
)
