package ru.netology.yandexmaps.entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.netology.yandexmaps.dto.Location

@Entity
data class LocationEntity constructor(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val latitude: Double,
    val longitude: Double,
    val title: String
) {
    fun toDto() = Location(
        id = id,
        latitude = latitude,
        longitude = longitude,
        title = title
    )

    companion object {
        fun fromDto(location: Location) = LocationEntity(
            id = location.id,
            latitude = location.latitude,
            longitude = location.longitude,
            title = location.title
        )
    }
}