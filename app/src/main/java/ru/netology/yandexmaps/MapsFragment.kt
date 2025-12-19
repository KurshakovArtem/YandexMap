package ru.netology.yandexmaps

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.yandex.mapkit.Animation
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.layers.ObjectEvent
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.mapkit.user_location.UserLocationObjectListener
import com.yandex.mapkit.user_location.UserLocationView
import com.yandex.runtime.ui_view.ViewProvider
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.netology.yandexmaps.databinding.FragmentMapsBinding
import ru.netology.yandexmaps.databinding.LocationBinding
import ru.netology.yandexmaps.viewmodel.LocationViewModel

class MapsFragment : Fragment() {

    companion object {
        const val LATITUDE = "LATITUDE_KEY"
        const val LONGITUDE = "LONGITUDE_KEY"
    }

    private var mapView: MapView? = null
    private lateinit var userLocation: UserLocationLayer

    private val listener = object : InputListener {
        override fun onMapTap(p0: Map, p1: Point) = Unit

        override fun onMapLongTap(
            p0: Map,
            point: Point
        ) {
            AddLocationDialog.newInstance(point.latitude, point.longitude)
                .show(childFragmentManager, null)
        }
    }

    private val locationObjectListener = object : UserLocationObjectListener {
        override fun onObjectAdded(p0: UserLocationView) = Unit

        override fun onObjectRemoved(p0: UserLocationView) = Unit

        override fun onObjectUpdated(
            p0: UserLocationView,
            p1: ObjectEvent
        ) {
            userLocation.cameraPosition()?.target?.let {
                mapView?.mapWindow?.map?.move(CameraPosition(it, 10F, 0F, 0F))
            }
            userLocation.setObjectListener(null)
        }
    }

    private val viewModel by viewModels<LocationViewModel>()

    private val placemarkTapListener = MapObjectTapListener { mapObject, _ ->
        val markId = mapObject.userData as? Long ?: return@MapObjectTapListener true
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.locations.collectLatest { locations ->
                val title = locations.find { it.id == markId }?.title ?: "Не найдено"
                Toast.makeText(
                    requireContext(),
                    (title),
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
        true
    }


    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                MapKitFactory.getInstance().resetLocationManagerToDefault()
                userLocation.cameraPosition()?.target?.also {
                    val map = mapView?.mapWindow?.map ?: return@registerForActivityResult
                    val cameraPosition = map.cameraPosition
                    map.move(
                        CameraPosition(
                            it,
                            cameraPosition.zoom,
                            cameraPosition.azimuth,
                            cameraPosition.tilt,
                        )
                    )
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Необходимо разрешение",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapKitFactory.initialize(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val binding = FragmentMapsBinding.inflate(inflater, container, false)

        mapView = binding.map.apply {
            userLocation = MapKitFactory.getInstance().createUserLocationLayer(mapWindow)
            userLocation.isVisible = true
            userLocation.isHeadingModeActive = false

            mapWindow.map.addInputListener(listener)

            val collection = mapWindow.map.mapObjects.addCollection()
            viewLifecycleOwner.lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.locations.collectLatest { locations ->
                        collection.clear()
                        locations.forEach { location ->
                            val placeBinding = LocationBinding.inflate(layoutInflater)
                            placeBinding.title.text = location.title
                            collection.addPlacemark(
                                Point(location.latitude, location.longitude),
                                ViewProvider(placeBinding.root)
                            ).apply {
                                userData = location.id
                            }
                        }
                    }
                }
            }
            collection.addTapListener(placemarkTapListener)

            val arguments = arguments
            if (arguments != null &&
                arguments.containsKey(LATITUDE) &&
                arguments.containsKey(LONGITUDE)
            ) {
                val cameraPosition = mapWindow.map.cameraPosition
                mapWindow.map.move(
                    CameraPosition(
                        Point(arguments.getDouble(LATITUDE), arguments.getDouble(LONGITUDE)),
                        10F,
                        cameraPosition.azimuth,
                        cameraPosition.tilt,
                    )
                )
                arguments.remove(LATITUDE)
                arguments.remove(LONGITUDE)
            } else {
                userLocation.setObjectListener(locationObjectListener)
            }
        }

        with(binding) {
            zoomIn.setOnClickListener {
                map.mapWindow.map.move(
                    CameraPosition(
                        map.mapWindow.map.cameraPosition.target,
                        map.mapWindow.map.cameraPosition.zoom + 1, 0.0f, 0.0f
                    ),
                    Animation(Animation.Type.SMOOTH, 1F),
                    null
                )
            }

            zoomOut.setOnClickListener {
                map.mapWindow.map.move(
                    CameraPosition(
                        map.mapWindow.map.cameraPosition.target,
                        map.mapWindow.map.cameraPosition.zoom - 1, 0.0f, 0.0f
                    ),
                    Animation(Animation.Type.SMOOTH, 1F),
                    null
                )
            }

            mapMenu.setOnClickListener {
                findNavController().navigate(R.id.action_mapsFragment_to_locationsFragment)
            }

            myLocation.setOnClickListener {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentMapsBinding.bind(view)

        val mapView = binding.map
        subscribeToLifecycle(mapView)
    }

    private fun subscribeToLifecycle(mapView: MapView) {
        viewLifecycleOwner.lifecycle.addObserver(
            object : LifecycleEventObserver {
                override fun onStateChanged(
                    source: LifecycleOwner,
                    event: Lifecycle.Event
                ) {
                    when (event) {
                        Lifecycle.Event.ON_START -> {
                            MapKitFactory.getInstance().onStart()
                            mapView.onStart()
                        }

                        Lifecycle.Event.ON_STOP -> {
                            mapView.onStop()
                            MapKitFactory.getInstance().onStop()
                        }

                        Lifecycle.Event.ON_DESTROY -> source.lifecycle.removeObserver(this)

                        else -> Unit
                    }
                }

            }
        )
    }
}