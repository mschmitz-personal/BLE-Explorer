package com.example.bleexplorer // Or your adapters sub-package

import android.annotation.SuppressLint
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.example.bleexplorer.databinding.ListItemCharacteristicDetailsBinding
import com.example.blelibrary.BleCharacteristic
import com.example.blelibrary.BleDeviceManager

class CharacteristicListAdapter(
    context: Context,
    private val characteristics: List<BluetoothGattCharacteristic>,
    private val bleDeviceManager: BleDeviceManager
) : ArrayAdapter<BluetoothGattCharacteristic>(context, 0, characteristics) // Use 0 for resource ID as we inflate manually
{
    companion object {
        const val TAG = "CharacteristicListAdapter"
    }

    // ViewHolder pattern for efficient scrolling
    private class ViewHolder(view: View) {
        val binding = ListItemCharacteristicDetailsBinding.bind(view) // Use ViewBinding
        // val nameTextView: TextView = view.findViewById(R.id.textViewDeviceName) // Old way
        // val addressTextView: TextView = view.findViewById(R.id.textViewDeviceAddress) // Old way
    }

    @SuppressLint("MissingPermission") // For device.name and device.address
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            // If there's no view to reuse, inflate a new one
            val inflater = LayoutInflater.from(context)
            val binding = ListItemCharacteristicDetailsBinding.inflate(inflater, parent, false)
            view = binding.root
            viewHolder = ViewHolder(view)
            view.tag = viewHolder // Store the holder for reuse
        } else {
            // Reuse the existing view
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        // Get the BluetoothDevice for the current position
        val characteristic = getItem(position) // getItem() is from ArrayAdapter

        // Populate the views with data from the device object
        if (characteristic != null) {
            val characteristicUuidStr = characteristic.uuid.toString()
            val bleCharacteristic     = BleCharacteristic.fromUUIDString(characteristicUuidStr)

            // set text fields
            viewHolder.binding.textViewCharacteristicName.text = bleCharacteristic?.displayName ?: "Unknown Characteristic"
            viewHolder.binding.textViewCharacteristicUuid.text = characteristicUuidStr

            // decide if buttons are enabled
            val properties = characteristic.properties
            val canRead = (properties and BluetoothGattCharacteristic.PROPERTY_READ) != 0
            val canNotify = (properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0
            val canIndicate = (properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0

            viewHolder.binding.buttonRead.isEnabled = canRead
            viewHolder.binding.buttonSubscribe.isEnabled = canNotify // || canIndicate

            // set listener on read button
            viewHolder.binding.buttonRead.setOnClickListener {

                val characteristicsName = BleCharacteristic.getSafeName(characteristic.uuid)
                Log.d(TAG, "Listener() for Read button: called for characteristic '$characteristicsName'")

                try {
                    bleDeviceManager.readCharacteristic(characteristic.service.uuid, characteristic.uuid)
                    Log.e(ActivityManageDevice.Companion.TAG, "Listener() for characteristics list: Reading characteristic '$characteristicsName' succeeded")
                } catch (e: Exception) {
                    Log.e(ActivityManageDevice.Companion.TAG, "Listener() for characteristics list: Error reading characteristic '$characteristicsName'", e)
                    Toast.makeText(context, "Error reading characteristic '$characteristicsName'", Toast.LENGTH_LONG).show()
                }

                Log.d(TAG, "Listener() for Read button: finished with characteristic $characteristicUuidStr")
            }

            // set listener on subscribe button
            viewHolder.binding.buttonSubscribe.setOnClickListener {
                val characteristicsName = BleCharacteristic.getSafeName(characteristic.uuid)
                Log.d(TAG, "Listener() for Subscribe button: called for characteristic '$characteristicsName'")

                try {
                    bleDeviceManager.setCharacteristicNotification(characteristic.service.uuid, characteristic.uuid, true)
                    Log.e(ActivityManageDevice.Companion.TAG, "Listener() for Subscribe button: Subscribing characteristic '$characteristicsName' succeeded")
                } catch (e: Exception) {
                    Log.e(ActivityManageDevice.Companion.TAG, "Listener() for Subscribe button: Error subscribing characteristic '$characteristicsName'", e)
                    Toast.makeText(context, "Error subscribing characteristic '$characteristicsName'", Toast.LENGTH_LONG).show()
                }

                Log.d(TAG, "Listener() for Subscribe button: finished with characteristic $characteristicUuidStr")
            }
        }
        return view
    }
}