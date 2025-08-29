package com.example.blelibrary

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import java.util.UUID

class BleDeviceManager(private val context: Context, private val listener: BleDeviceEventsListener) {

    companion object {
        const val TAG = "BleDeviceManager"

        // GATT Standard Characteristics (often in Device Information Service 0x180A)
        val MANUFACTURER_NAME_STRING_UUID: UUID = UUID.fromString("00002a29-0000-1000-8000-00805f9b34fb")
        val MODEL_NUMBER_STRING_UUID: UUID = UUID.fromString("00002a24-0000-1000-8000-00805f9b34fb")
        val SERIAL_NUMBER_STRING_UUID: UUID = UUID.fromString("00002a25-0000-1000-8000-00805f9b34fb")
        val FIRMWARE_REVISION_STRING_UUID: UUID = UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb")
        val HARDWARE_REVISION_STRING_UUID: UUID = UUID.fromString("00002a27-0000-1000-8000-00805f9b34fb")
        val SOFTWARE_REVISION_STRING_UUID: UUID = UUID.fromString("00002a28-0000-1000-8000-00805f9b34fb")

        // Client Characteristic Configuration Descriptor UUID (used for enabling notifications/indications)
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothGatt: BluetoothGatt? = null
    private var bleQueue = BleQueue()

    interface BleDeviceEventsListener {
        fun onConnectionStateChanged(deviceName: String?, connected: Boolean)
        fun onServicesDiscovered(services: List<BluetoothGattService>) // Pass names and UUIDs
        fun onDataReceived(characteristicUuid: UUID, data: ByteArray)
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission") // Permissions for connect should be checked by caller
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            Log.d(TAG, "onConnectionStateChange(): called")

            val deviceName = gatt?.device?.name ?: gatt?.device?.address ?: "Unknown Device"
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.d(TAG, "onConnectionStateChange(): Connected to $deviceName. Attempting to start service discovery...")
                    bluetoothGatt = gatt
                    listener.onConnectionStateChanged(deviceName, true)
                    val discoveryInitiated = bluetoothGatt?.discoverServices()
                    Log.d(TAG, "onConnectionStateChange(): Service discovery initiated: $discoveryInitiated")
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.d(TAG, "onConnectionStateChange(): Disconnected from $deviceName")
                    gatt?.close()
                    bluetoothGatt = null
                    listener.onConnectionStateChanged(deviceName, false)
                }
            }

            Log.d(TAG, "onConnectionStateChange(): finished")
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            Log.d(TAG, "onServicesDiscovered(): called")

            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.e(TAG, "onServicesDiscovered(): Service discovery failed with status: $status. GATT services: ${gatt?.services}, aborting")
                return
            }

            Log.d(TAG, "onServicesDiscovered(): Services discovered successfully for ${gatt?.device?.address}")
            Log.d(TAG, "onServicesDiscovered(): Number of services raw: ${gatt?.services?.size ?: "null"}")

            // init BLE queue to be used for this service
            bleQueue.init(gatt!!)

            // built a list of services and characteristics for raising event
            val discoveredServiceList = mutableListOf<BluetoothGattService>()
            gatt?.services?.forEach { service ->
                val serviceName = BleService.getSafeName(service.uuid)
                Log.d(TAG, "onServicesDiscovered(): Service found: $serviceName (${service.uuid})")
                discoveredServiceList.add(service)

                // out of curiosity log the characteristics and see if we can map them
                service.characteristics.forEach { characteristic ->
                    val charName = BleCharacteristic.getSafeName(characteristic.uuid)
                    Log.d(TAG, "onServicesDiscovered():   Characteristic: $charName (${characteristic.uuid})")
                }
            }
            Log.d(TAG, "onServicesDiscovered(): Prepared ${discoveredServiceList.size} services to send to listener.")
            listener.onServicesDiscovered(discoveredServiceList)

            // when listener returns process any added queue items
            bleQueue.processQueue()

            Log.d(TAG, "onServicesDiscovered(): finished")
        }

        @Deprecated("Used by Android BLE library, suppress the warning")
        @SuppressLint("MissingPermission")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray, // This is the new syntax for API 33+
            status: Int
        ) {
            Log.d(TAG, "onCharacteristicRead_1(): called")

            // This method is for SDK < 33.
            // For SDK >= 33, the one with (gatt, characteristic, value, status) is called.
            // To maintain compatibility, you can call the newer one from here if needed,
            // or handle it separately. For simplicity, we assume one will be called.
            // Let's call the common processing logic.
            processCharacteristicRead(gatt, characteristic, value, status)

            Log.d(TAG, "onCharacteristicRead_1(): finished")
        }

        @SuppressLint("MissingPermission")
        // This is the callback for Android 13 (API 33) and above
        // The @Deprecated method above is for older versions.
        // The system calls the most appropriate one.
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int // Order of status and value is swapped in the old callback
        ) {
            Log.d(TAG, "onCharacteristicRead_2(): called")

            // This is the old onCharacteristicRead signature.
            // The one with (gatt, characteristic, value, status) is for API 33+.
            // The BLE library calls the appropriate version. We just need to ensure
            // the data is correctly retrieved.
            // characteristic.value will contain the data.
            processCharacteristicRead(gatt, characteristic, characteristic.value ?: byteArrayOf(), status)

            Log.d(TAG, "onCharacteristicRead_2(): finished")
        }

        // Helper function to process characteristic read from either callback signature
        @SuppressLint("MissingPermission")
        private fun processCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            Log.d(TAG, "processCharacteristicRead(): called")

            val characteristicName = BleCharacteristic.getSafeName(characteristic.uuid)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d(TAG, "processCharacteristicRead(): Characteristic read SUCCESS: $characteristicName, UUID: ${characteristic.uuid}, Value: ${value.toHexString()}")
                listener.onDataReceived(characteristic.uuid, value)
            } else {
                Log.d(TAG, "processCharacteristicRead(): Characteristic read FAILED for $characteristicName, UUID: ${characteristic.uuid}, Status: $status")
                // Optionally, notify listener of read failure:
                // listener.onCharacteristicReadFailed(characteristic.uuid, status)
            }

            Log.d(TAG, "processCharacteristicRead(): finished")
        }


        @Deprecated("Used by Android BLE library, suppress the warning")
        @SuppressLint("MissingPermission")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray // For API 33+
        ) {
            Log.d(TAG, "onCharacteristicChanged_1(): called")

            // This callback is for API 33+.
            // Process the changed characteristic value.
            processCharacteristicChanged(gatt, characteristic, value)

            Log.d(TAG, "onCharacteristicChanged()_2: finished")
        }

        @SuppressLint("MissingPermission")
        // This is the callback for Android versions older than 13 (API 33)
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            Log.d(TAG, "onCharacteristicChanged_2(): called")

            // This callback is for pre-API 33.
            // The value is in characteristic.value
            // Process the changed characteristic value, now available in characteristic.value
            processCharacteristicChanged(gatt, characteristic, characteristic.value ?: byteArrayOf())

            Log.d(TAG, "onCharacteristicChanged_2(): finished")
        }

        // Helper function to process characteristic changed from either callback signature
        @SuppressLint("MissingPermission")
        private fun processCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ){
            Log.d(TAG, "processCharacteristicChanged(): called")

            val characteristicName = BleCharacteristic.getSafeName(characteristic.uuid)
            Log.d(TAG, "processCharacteristicChanged(): Characteristic CHANGED: $characteristicName, UUID: ${characteristic.uuid}, New Value: ${value.toHexString()}")
            listener.onDataReceived(characteristic.uuid, value) // Use the same listener method for now

            Log.d(TAG, "processCharacteristicChanged(): finished")
        }


        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onDescriptorWrite(gatt: BluetoothGatt?, descriptor: BluetoothGattDescriptor?, status: Int) {
            Log.d(TAG, "onDescriptorWrite(): called")

            super.onDescriptorWrite(gatt, descriptor, status)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d(TAG, "onDescriptorWrite(): Descriptor ${descriptor?.uuid} written successfully for characteristic ${descriptor?.characteristic?.uuid}")
            } else {
                Log.e(TAG, "onDescriptorWrite(): Failed to write descriptor ${descriptor?.uuid}, status: $status for characteristic ${descriptor?.characteristic?.uuid}")
            }
            // Whether success or failure, mark the current operation as done and process next
            bleQueue.markOperationFinished()
            bleQueue.processQueue()

            Log.d(TAG, "onDescriptorWrite(): finished")
        }

        // TODO: You should also implement onCharacteristicWrite if you plan to write to control points, etc.
        // TODO: override fun onCharacteristicWrite(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic?, status: Int) { ... }
    }

    @SuppressLint("MissingPermission") // Caller (MainActivity) must ensure permissions
    fun connectToDevice(deviceAddress: String) {
        Log.d(TAG, "connectToDevice(): called")

        // check permissions
        val missingPermissions = getMissingPermissions(context)
        Log.d(TAG, "connectToDevice(): Missing permissions: $missingPermissions")
        if (missingPermissions.isNotEmpty()) { // Check connect permission too
            Log.d(TAG, "connectToDevice(): Connect denied, missing BLUETOOTH_CONNECT permission.")
            throw BleMissingPermissionsException("BLUETOOTH_CONNECT permission not granted.")
        }

        // search for device
        Log.d(TAG, "connectToDevice(): Getting remote device: $deviceAddress")
        val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
        if (device == null) {
            Log.d(TAG, "connectToDevice(): Device not found: $deviceAddress")
            throw BleDeviceNotFoundException("Device not found with address: $deviceAddress")
        }

        // Close any existing GATT connection
        Log.d(TAG, "connectToDevice(): Closing existing GATT connection...")
        bluetoothGatt?.close()
        bluetoothGatt = null

        Log.d(TAG, "connectToDevice(): Connecting to ${device.name ?: device.address}...")
        bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        if(bluetoothGatt == null) {
            Log.d(TAG, "connectToDevice(): Failed to connect to ${device.name ?: device.address}")
            throw BleConnectToDeviceFailedException("Failed to connect to ${device.name ?: device.address}")
        }
        Log.d(TAG, "connectToDevice(): Connected successfully to device ${device.name ?: device.address}")

        Log.d(TAG, "connectToDevice(): finished")
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        Log.d(TAG, "disconnect(): called")

        Log.d(TAG, "disconnect(): Disconnecting from ${bluetoothGatt?.device?.name ?: bluetoothGatt?.device?.address}...")
        bluetoothGatt?.disconnect()
        // gatt?.close() is called in onConnectionStateChange after disconnection

        Log.d(TAG, "disconnect(): finished")
    }

    @SuppressLint("MissingPermission") // Permissions should be checked before calling
    fun readCharacteristic(serviceUuid: UUID, characteristicUuid: UUID) {
        Log.d(TAG, "readCharacteristic(): called")

        if (bluetoothGatt == null) {
            Log.e(TAG, "readCharacteristic(): Error: BluetoothGatt not initialized. Cannot read characteristic.")
            throw BleNotConnectedException("BluetoothGatt not initialized. Did you connect to the device first?")
        }
        val service = bluetoothGatt?.getService(serviceUuid)
        if (service == null) {
            Log.e(TAG, "readCharacteristic(): Throwing Error 'Service $serviceUuid not found.'")
            throw BleServiceNotFoundException("Service $serviceUuid not found.")
        }

        val characteristic = service.getCharacteristic(characteristicUuid)
        if (characteristic == null) {
            Log.e(TAG, "readCharacteristic(): Throwing Error: 'Characteristic $characteristicUuid not found in service $serviceUuid.'")
            throw BleCharacteristicNotFoundException("Characteristic $characteristicUuid not found in service $serviceUuid.")
        }

        if ((characteristic.properties and BluetoothGattCharacteristic.PROPERTY_READ) == 0) {
            Log.e(TAG, "readCharacteristic(): Throwing Error: 'Characteristic $characteristicUuid does not support READ property.'")
            throw BleCharacteristicReadNotSupportedException("Characteristic $characteristicUuid does not support READ property.")
        }

        val success = bluetoothGatt?.readCharacteristic(characteristic) ?: false
        if (!success) {
            Log.e(TAG, "readCharacteristic(): Throwing Error 'Failed to initiate read for characteristic $characteristicUuid'")
            throw BleCharacteristicReadFailedException("Failed to initiate read for characteristic $characteristicUuid")
        }

        val characteristicName = BleCharacteristic.getSafeName(characteristicUuid)
        Log.d(TAG, "readCharacteristic(): Initiated read for characteristic: $characteristicName")

        Log.d(TAG, "readCharacteristic(): finished")
    }

    @SuppressLint("MissingPermission") // Permissions should be checked before calling
    fun setCharacteristicNotification(serviceUuid: UUID, characteristicUuid: UUID, enable: Boolean): Boolean {
        Log.d(TAG, "readCharacteristic(): called")

        // Not much to do here, just enqueue the operation
        bleQueue.enqueueOperation( BleOperation.Notification(serviceUuid, characteristicUuid, enable) )
        bleQueue.processQueue()

        Log.d(TAG, "setCharacteristicNotification(): finished")

        // TODO: implement functions for directly execute this and for enqueing it
        // due to this being a queue, we really do not know if this was a success or not
        return true

        //
        // original implementation commented out, as this is happening in the queue
        //
        //        if (bluetoothGatt == null) {
        //            Log.d(TAG, "Error: BluetoothGatt not initialized. Cannot set notification.")
        //            return false
        //        }
        //        val service = bluetoothGatt?.getService(serviceUuid)
        //        if (service == null) {
        //            Log.d(TAG, "Error: Service $serviceUuid not found.")
        //            return false
        //        }
        //        val characteristic = service.getCharacteristic(characteristicUuid)
        //        if (characteristic == null) {
        //            Log.d(TAG, "Error: Characteristic $characteristicUuid not found in service $serviceUuid.")
        //            return false
        //        }
        //
        //        // Check if characteristic supports NOTIFY or INDICATE
        //        val properties = characteristic.properties
        //        val supportsNotify = (properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0
        //        val supportsIndicate = (properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) > 0
        //
        //        if (!supportsNotify && !supportsIndicate) {
        //            Log.d(TAG, "Error: Characteristic ${getCharacteristicNameFromUUID(characteristicUuid)} supports neither NOTIFY nor INDICATE.")
        //            return false
        //        }
        //
        //        val success = bluetoothGatt?.setCharacteristicNotification(characteristic, enable)
        //        if (success != true) {
        //            Log.d(TAG, "Failed to ${if (enable) "enable" else "disable"} setCharacteristicNotification on $characteristicUuid.")
        //            return false
        //        }
        //
        //        val descriptor = characteristic.getDescriptor(CCCD_UUID)
        //        if (descriptor == null) {
        //            Log.d(TAG, "Error: CCCD descriptor not found for characteristic $characteristicUuid. Notification/Indication may not work.")
        //            // Some devices might work without writing to CCCD if notification is the default,
        //            // but it's standard practice to write to it.
        //            return true // setCharacteristicNotification itself might have succeeded.
        //        }
        //
        //        val payload = when {
        //            enable && supportsIndicate -> BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
        //            enable && supportsNotify -> BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
        //            else -> BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
        //        }
        //
        //        Log.d(TAG, "${if (enable) "Enabling" else "Disabling"} ${if (supportsIndicate) "indications" else "notifications"} for ${getCharacteristicNameFromUUID(characteristicUuid)}")
        //
        //        // Write to CCCD
        //        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        //            val writeResult = bluetoothGatt?.writeDescriptor(descriptor, payload)
        //            // Note: In API 33+, writeDescriptor has a return value indicating status.
        //            // For simplicity here, we're assuming it initiates. You'd check writeResult.
        //            Log.d(TAG, "Writing to CCCD for $characteristicUuid initiated with result code: $writeResult (API 33+)")
        //            if (writeResult != BluetoothGatt.GATT_SUCCESS && writeResult != null){ // null means not yet initiated or other error
        //                Log.d(TAG, "writeDescriptor for CCCD failed with $writeResult")
        //                return false
        //            }
        //        } else {
        //            // For older APIs, call descriptor.setValue and then writeDescriptor
        //            if (!descriptor.setValue(payload)) {
        //                Log.d(TAG, "Failed to set CCCD value for $characteristicUuid locally.")
        //                return false
        //            }
        //            if (bluetoothGatt?.writeDescriptor(descriptor) != true) {
        //                Log.d(TAG, "Failed to initiate write to CCCD for $characteristicUuid.")
        //                return false
        //            }
        //        }
        //        Log.d(TAG, "Write to CCCD for ${getCharacteristicNameFromUUID(characteristicUuid)} initiated successfully.")
        //        return true
    }

    // Call this from MainActivity's onResume
    fun resume() {
        Log.d(TAG, "resume(): called")
        // You might want to re-check Bluetooth status or re-initialize something if needed,
        // but for now, it can be simple.
        // If a scan was interrupted by onPause, you might decide whether to resume it or not based on app policy.
        Log.d(TAG, "resume(): Currently doing nothing here ...")

        Log.d(TAG, "resume(): finished")
    }

    // Call this from MainActivity's onPause
    @SuppressLint("MissingPermission") // Permissions should have been granted for prior operations
    fun pause() {
        Log.d(TAG, "pause(): called")

        Log.d(TAG, "pause(): Currently doing nothing here ...")
        // Depending on your app's requirements, you might also consider disconnecting
        // from a connected device if the app is paused for a long time,
        // but for now, we'll keep the connection alive.

        Log.d(TAG, "pause(): finished")
    }

    // Call this from MainActivity's onDestroy
    @SuppressLint("MissingPermission") // Permissions should have been granted for prior operations
    fun cleanup() {
        Log.d(TAG, "cleanup(): called")

        Log.d(TAG, "cleanup(): BLE Device Manager cleaning up...")
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        Log.d(TAG, "cleanup(): BLE Device Manager cleanup complete.")

        Log.d(TAG, "cleanup(): called")
    }


    // wrapper
    fun init() {
        Log.d(TAG, "init(): called")

        try {
            bluetoothAdapter = initBluetooth(context)
        } catch (e: BleNotSupportedException) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Bluetooth not supported on this device.")
            throw e
        } catch (e: BleNotEnabledException) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Bluetooth is not enabled.")
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Unknown error: ${e.message}")
        }

        Log.d(TAG, "init(): finished")
    }

    fun isBluetoothEnabled(): Boolean {
        return isBluetoothEnabled(this.context)
    }
}
