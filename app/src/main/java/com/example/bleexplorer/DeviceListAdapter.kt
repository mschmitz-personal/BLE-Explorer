package com.example.bleexplorer // Or your adapters sub-package

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.example.bleexplorer.databinding.ListItemDeviceDetailsBinding

class DeviceListAdapter(
    context: Context,
    private val devices: List<BluetoothDevice>
) : ArrayAdapter<BluetoothDevice>(context, 0, devices) { // Use 0 for resource ID as we inflate manually

    companion object {
        const val TAG = "DeviceListAdapter"
    }

    // ViewHolder pattern for efficient scrolling
    private class ViewHolder(view: View) {
        val binding = ListItemDeviceDetailsBinding.bind(view) // Use ViewBinding
    }

    @SuppressLint("MissingPermission") // For device.name and device.address
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            // If there's no view to reuse, inflate a new one
            val inflater = LayoutInflater.from(context)
            val binding = ListItemDeviceDetailsBinding.inflate(inflater, parent, false)
            view = binding.root
            viewHolder = ViewHolder(view)
            view.tag = viewHolder // Store the holder for reuse
        } else {
            // Reuse the existing view
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        // Get the BluetoothDevice for the current position
        val device = getItem(position) // getItem() is from ArrayAdapter

        // Populate the views with data from the device object
        if (device != null) {
            val deviceName = device.name ?: "Unknown Device"
            val deviceAddress = device.address ?: "No Address"

            viewHolder.binding.textViewDeviceName.text = deviceName
            viewHolder.binding.textViewDeviceAddress.text = deviceAddress
        }
        return view
    }
}