package ru.netology.yandexmaps

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import ru.netology.yandexmaps.dto.Location
import ru.netology.yandexmaps.viewmodel.LocationViewModel

class AddLocationDialog: DialogFragment() {

    companion object{
        private const val ID_KEY = "ID_KEY"
        private const val LATITUDE = "LATITUDE_KEY"
        private const val LONGITUDE = "LONGITUDE_KEY"
        fun newInstance(latitude: Double, longitude: Double, id: Long? = null) = AddLocationDialog().apply {
            arguments = bundleOf(LATITUDE to latitude, LONGITUDE to longitude, ID_KEY to id)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewModel by viewModels<LocationViewModel>()
        val view = AppCompatEditText(requireContext())
        return AlertDialog.Builder(requireContext())
            .setView(view)
            .setTitle("Введите название")
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val text = view.text?.toString()?.takeIf { it.isNotBlank() } ?: run {
                    Toast.makeText(requireContext(), "Пустое название", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.insertLocation(
                    Location(
                        id = requireArguments().getSerializable(ID_KEY) as? Long ?: 0,
                        latitude = requireArguments().getDouble(LATITUDE),
                        longitude = requireArguments().getDouble(LONGITUDE),
                        title = text,
                    )
                )
            }
            .create()
    }





}