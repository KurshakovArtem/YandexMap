package ru.netology.yandexmaps.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import ru.netology.yandexmaps.db.LocationDB
import ru.netology.yandexmaps.dto.Location
import ru.netology.yandexmaps.entity.LocationEntity


class LocationViewModel(context: Application) : AndroidViewModel(context) {

    private val dao = LocationDB.getInstance(context).locationDao
    val locations = dao.getAll().map {
        it.map(LocationEntity::toDto)
    }

    fun insertLocation(location: Location) {
        viewModelScope.launch {
            dao.insert(LocationEntity.fromDto(location))
        }
    }

    fun removeLocation(id: Long) {
        viewModelScope.launch {
            dao.removeById(id)
        }
    }
}