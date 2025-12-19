package ru.netology.yandexmaps.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.yandexmaps.R
import ru.netology.yandexmaps.databinding.LocationItemBinding
import ru.netology.yandexmaps.dto.Location


interface MapListener {
    fun onText(location: Location) {}
    fun onRemove(location: Location) {}
    fun onEdit(location: Location) {}
}


class LocationAdapter(
    private val mapListener: MapListener
) : ListAdapter<Location, LocationViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LocationViewHolder {
        val binding =
            LocationItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LocationViewHolder(binding, mapListener)
    }

    override fun onBindViewHolder(
        holder: LocationViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }
}

class LocationViewHolder(
    private val binding: LocationItemBinding,
    private val listener: MapListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(location: Location) = with(binding) {
        title.text = location.title
        title.setOnClickListener {
            listener.onText(location)
        }
        menu.setOnClickListener {
            println("Кнопка нажата")
            PopupMenu(it.context, it).apply {
                inflate(R.menu.options_locations)
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.remove -> {
                            listener.onRemove(location)
                            true
                        }

                        R.id.edit -> {
                            listener.onEdit(location)
                            true
                        }

                        else -> false
                    }
                }

            }.show()
        }
    }
}

object DiffCallback : DiffUtil.ItemCallback<Location>() {
    override fun areItemsTheSame(
        oldItem: Location,
        newItem: Location
    ): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: Location,
        newItem: Location
    ): Boolean = oldItem == newItem
}