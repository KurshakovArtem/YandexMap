package ru.netology.yandexmaps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.netology.yandexmaps.adapter.LocationAdapter
import ru.netology.yandexmaps.adapter.MapListener
import ru.netology.yandexmaps.databinding.FragmentLocationBinding
import ru.netology.yandexmaps.dto.Location
import ru.netology.yandexmaps.viewmodel.LocationViewModel

class LocationsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val binding = FragmentLocationBinding.inflate(inflater, container, false)

        val viewModel by viewModels<LocationViewModel>()

        val adapter = LocationAdapter(object : MapListener {
            override fun onText(location: Location) {
                findNavController().navigate(
                    R.id.action_locationsFragment_to_mapsFragment, bundleOf(
                        MapsFragment.LATITUDE to location.latitude,
                        MapsFragment.LONGITUDE to location.longitude
                    )
                )
            }

            override fun onRemove(location: Location) {
                viewModel.removeLocation(location.id)
            }

            override fun onEdit(location: Location) {
                AddLocationDialog.newInstance(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    id = location.id
                )
                    .show(childFragmentManager, null)
            }
        })

        binding.list.adapter = adapter

        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            viewModel.locations.collectLatest { locations ->
                adapter.submitList(locations)
                binding.empty.isVisible = locations.isEmpty()
            }
        }

        return binding.root
    }
}