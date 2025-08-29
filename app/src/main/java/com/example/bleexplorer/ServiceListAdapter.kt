package com.example.bleexplorer // Or your adapters sub-package

import android.annotation.SuppressLint
import android.bluetooth.BluetoothGattService
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.bleexplorer.databinding.ListItemServiceDetailsBinding
import com.example.blelibrary.BleService

class ServiceListAdapter(
    context: Context,
    private val services: List<BluetoothGattService>
) : ArrayAdapter<BluetoothGattService>(context, 0, services) { // Use 0 for resource ID as we inflate manually

    companion object {
        const val TAG = "ServiceListAdapter"
    }

    private var selectedPosition = -1

    fun setSelectedPosition(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    // ViewHolder pattern for efficient scrolling
    private class ViewHolder(view: View) {
        val binding = ListItemServiceDetailsBinding.bind(view) // Use ViewBinding
    }

    @SuppressLint("MissingPermission", "SetTextI18n") // For device.name and device.address
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            // If there's no view to reuse, inflate a new one
            val inflater = LayoutInflater.from(context)
            val binding = ListItemServiceDetailsBinding.inflate(inflater, parent, false)
            view = binding.root
            viewHolder = ViewHolder(view)
            view.tag = viewHolder // Store the holder for reuse
        } else {
            // Reuse the existing view
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        // Get the BluetoothDevice for the current position
        val service = getItem(position) // getItem() is from ArrayAdapter

        // Populate the views with data from the device object
        if (service != null) {
            val serviceUuidStr = service.uuid.toString()
            val bleService     = BleService.fromUUIDString(serviceUuidStr)

            viewHolder.binding.textViewServiceName.text = bleService?.displayName ?: "Unknown Service"
            viewHolder.binding.textViewServiceUuid.text = serviceUuidStr
            viewHolder.binding.textViewCharacteristicsCount.text = "${service.characteristics.size} characteristics"
        }

        // highlight selected item
        val color = if (position == selectedPosition) R.color.lightgray else R.color.transparent
        view.setBackgroundColor( ContextCompat.getColor(context,color) )

        return view
    }
}