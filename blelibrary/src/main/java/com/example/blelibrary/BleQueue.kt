package com.example.blelibrary

import android.Manifest
import android.bluetooth.*
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue

sealed class BleOperation {
    data class Notification(val serviceUuid: UUID, val characteristicUuid: UUID, val enable: Boolean) : BleOperation()
    data class ReadCharacteristic(val serviceUuid: UUID, val characteristicUuid: UUID) : BleOperation()
    // TODO: Add operation for WriteCharacteristic if needed
}

class BleQueue {
    companion object {
        const val TAG = "BleQueue"
        val CCCD_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }

    private val operationQueue: Queue<BleOperation> = ConcurrentLinkedQueue<BleOperation>()
    private var isOperationInProgress: Boolean = false
    private var currentGatt: BluetoothGatt? = null

    fun init(gatt: BluetoothGatt) {
        Log.d(TAG, "init(): called")

        currentGatt = gatt

        Log.d(TAG, "init(): clearing queue and setting isOperationInProgress to false")
        isOperationInProgress = false
        operationQueue.clear()

        Log.d(TAG, "init(): finished")
    }

    fun isInitialized(): Boolean {
        return currentGatt != null
    }

    fun markOperationFinished() {
        isOperationInProgress = false
    }


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun enqueueOperation(operation: BleOperation) {
        Log.d(TAG, "enqueueOperation(): called")

        if (!isInitialized()) {
            Log.e(TAG, "enqueueOperation(): BLE queue not initialized. Cannot enqueue operation.")
            return
        }

        Log.d(TAG, "enqueueOperation(): Enqueuing operation: $operation")
        operationQueue.add(operation)
        processQueue() // Attempt to process if nothing is in progress

        Log.d(TAG, "enqueueOperation(): finished")
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun processQueue() {
        Log.d(TAG, "processQueue(): called")

        if(!isInitialized()) {
            Log.e(TAG, "processQueue(): BLE queue not initialized. Cannot process any operation.")
            return
        }

        if (isOperationInProgress && !operationQueue.isEmpty()) {
            Log.d(TAG, "processQueue(): Last operation of BleQueue still in progress! Cannot process next operation yet.")
            return
        }

        if (operationQueue.isEmpty()) {
            Log.d(TAG, "processQueue(): Nothing to process. No more operations in queue.")
            return
        }

        isOperationInProgress = true // Mark that we are starting an operation
        val operation = operationQueue.poll() // Get the next operation

        when (operation) {
            is BleOperation.Notification -> {
                Log.d(TAG, "processQueue(): Processing operation $operation")
                processOperationNotification(operation)
            }
            is BleOperation.ReadCharacteristic -> {
                Log.d(TAG, "processQueue(): Operation $operation not processed, not implemented")
                // TODO: implement ReadCharacteristic
            }
            // TODO: implement WriteCharacteristic
        }

        Log.d(TAG, "processQueue(): finished")
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    @Suppress("DEPRECATION")
    private fun processOperationNotification(operation: BleOperation.Notification) {
        Log.d(TAG, "processOperationNotification(): called")

        Log.d(TAG, "processOperationNotification(): Processing EnableNotification for ${operation.characteristicUuid}")

        val characteristicsName = BleCharacteristic.getSafeName(operation.characteristicUuid)

        // check if service exists
        val service = currentGatt?.getService(operation.serviceUuid)
        if (service == null) {
            Log.e(BleDeviceManager.Companion.TAG, "processOperationNotification(): Error 'Service $operation.serviceUuid not found.'")
            markOperationFinished()
            processQueue()
            return
        }

        // check if charactereistic exists
        val characteristic = service?.getCharacteristic(operation.characteristicUuid)
        if (characteristic == null) {
            Log.e(TAG, "processOperationNotification(): Error 'Characteristic ${operation.characteristicUuid} not found for service ${operation.serviceUuid}")
            markOperationFinished()
            processQueue()
            return
        }

        // Check if characteristic supports NOTIFY or INDICATE
        val properties = characteristic.properties
        val supportsNotify =   (properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0
        val supportsIndicate = (properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) > 0
        if (!supportsNotify && !supportsIndicate) {
            val charName = BleCharacteristic.getSafeName(operation.characteristicUuid)
            Log.e(TAG, "processOperationNotification(): Error 'Characteristic $charName supports neither NOTIFY nor INDICATE.'")
            markOperationFinished()
            processQueue()
            return
        }

        // 1. try to set notification based on enable flag
        val success = currentGatt?.setCharacteristicNotification(characteristic, operation.enable)
        if (success != true) {
            Log.d(BleDeviceManager.Companion.TAG, "processOperationNotification(): Failed to ${if (operation.enable) "enable" else "disable"} setCharacteristicNotification on $operation.characteristicUuid.")
            markOperationFinished()
            processQueue()
            return
        }

        // 2. Get the CCCD descriptor and write to it
        val descriptor = characteristic.getDescriptor(CCCD_UUID)
        if (descriptor == null) {
            Log.e(TAG, "processOperationNotification(): CCCD descriptor not found for characteristic ${characteristic.uuid}. Notification/Indication may not work.")
            markOperationFinished()
            processQueue()
            return
        }

        // decide on CCCD paylod based on supported features
        val payload = when {
            operation.enable && supportsIndicate    -> BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            operation.enable && supportsNotify      -> BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            else                                    -> BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE
        }
        Log.d(TAG, "${if (operation.enable) "Enabling" else "Disabling"} ${if (supportsIndicate) "indications" else "notifications"} for $characteristicsName")


        // Write to CCCD
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val writeResult = currentGatt?.writeDescriptor(descriptor, payload)
            Log.d(TAG, "processOperationNotification(): Writing to CCCD for $operation.characteristicUuid initiated with result code: $writeResult (API 33+)")
            if (writeResult != BluetoothGatt.GATT_SUCCESS && writeResult != null){ // null means not yet initiated or other error
                Log.d(TAG, "processOperationNotification(): writeDescriptor for CCCD failed with $writeResult")
                markOperationFinished()
                processQueue()
                return
            }
        } else {
            // For older APIs, call descriptor.setValue and then writeDescriptor
            if (!descriptor.setValue(payload)) {
                Log.d(TAG, "processOperationNotification(): Failed to set CCCD value for $operation.characteristicUuid locally.")
                markOperationFinished()
                processQueue()
                return
            }
            if (currentGatt?.writeDescriptor(descriptor) != true) {
                Log.d(TAG, "processOperationNotification(): Failed to initiate write to CCCD for $operation.characteristicUuid.")
                markOperationFinished()
                processQueue()
                return
            }
        }
        Log.d(BleDeviceManager.Companion.TAG, "Write to CCCD for $characteristicsName initiated successfully.")

        Log.d(TAG, "processOperationNotification(): finished")
    }
}