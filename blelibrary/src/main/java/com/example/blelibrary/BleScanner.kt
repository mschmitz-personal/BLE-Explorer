package com.example.blelibrary

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
//import androidx.activity.ComponentActivity
//import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.util.UUID
import java.util.ArrayList


class BleScanner(
    private val context: Context,
    private val listener: BleScannerEventListener
) {

    companion object {
        const val TAG = "BLEScanner"
    }

    // public class Variables
    // TODO: expose these as read-only utilizing "_" convention and getters
    var isScanning = false
    val discoveredDevices = ArrayList<BluetoothDevice>()
    var scanPeriodMillis: Int = 30000 // Default 30 seconds
    var currentScanProgress: Int = 0


    // private class variables
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private var bluetoothGatt: BluetoothGatt? = null
    private val handler = Handler(Looper.getMainLooper())

    // Event Listener Interface to be implemented by caller
    interface BleScannerEventListener {
        fun onDeviceFound(device: BluetoothDevice, deviceName: String, deviceAddress: String)
        fun onScanFinished(deviceCount: Int)
        fun onScanFailed(errorCode: Int, errorText: String)
        fun onProgress(secondsScanned: Int, scanPeriodSeconds: Int, noDevicesFound: Int)
        fun onBluetoothStateChanged()
        fun onLocationServicesStateChanged()
        fun onPermissionsChanged()
    }



    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d(TAG, "BluetoothStateReceiver: called")
            listener.onBluetoothStateChanged()
            Log.d(TAG, "BluetoothStateReceiver: finished")
        }
    }

    private val locationStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d(TAG, "locationStateReceiver: called")

            listener.onLocationServicesStateChanged()

            Log.d(TAG, "locationStateReceiver: finished")
        }
    }

    // initialize instance
    init {
        Log.d(TAG,"init Block: called")

        Log.d(TAG,"init Block: Registering Receivers")
        registerReceivers()

        Log.d(TAG,"init Block: finished")
    }


    private val leScanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission") // Assuming permissions checked before scan starts
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            Log.d(TAG,"onScanResult(): called")

            Log.d(TAG,"onScanResult(): adding device ${result?.device?.name} at ${result?.device?.address}")
            result?.device?.let { device -> addDiscoveredDevice(device) }

            Log.d(TAG,"onScanResult(): finished")
        }

        @SuppressLint("MissingPermission")
        override fun onBatchScanResults(results: List<ScanResult?>?) {
            Log.d(TAG,"onBatchScanResults(): called")

            results?.forEach { result ->
                Log.d(TAG,"onBatchScanResults(): adding device ${result?.device?.name} at ${result?.device?.address}")
                result?.device?.let { device -> addDiscoveredDevice(device) }
            }

            Log.d(TAG,"onBatchScanResults(): finished")
        }

        @SuppressLint("MissingPermission")
        private fun addDiscoveredDevice(device: BluetoothDevice) {
            Log.d(TAG,"addDiscoveredDevice(): called")

            if (discoveredDevices.none { it.address == device.address }) {
                val deviceName = device.name ?: "Unknown Device (${device.address})"
                discoveredDevices.add(device)
                listener.onDeviceFound(device, deviceName, device.address)
                Log.d(TAG, "addDiscoveredDevice(): Device found: $deviceName at ${device.address}")
            }

            Log.d(TAG,"addDiscoveredDevice(): finished")
        }

        override fun onScanFailed(errorCode: Int) {
            Log.d(TAG,"onScanFailed(): called")

            isScanning = false
            Log.e(TAG, "onScanFailed(): Scan Failed with error code: $errorCode")
            listener.onScanFailed(errorCode, "Scan Failed with error code: $errorCode")

            Log.d(TAG,"onScanFailed(): finished")
        }
    }

    @SuppressLint("MissingPermission") // Caller (MainActivity) must ensure permissions
    fun startScan(scanPeriodSeconds: Int, serviceFilterUUID: UUID? = null) {
        Log.d(TAG,"startScan(): called")

        scanPeriodMillis = scanPeriodSeconds * 1000

        if (!hasRequiredBluetoothPermissions()) {
            Log.d(TAG,"startScan(): Scan start denied, missing permissions, aborting.")
            listener.onScanFailed(PackageManager.PERMISSION_DENIED, "Required Bluetooth permissions not granted.") // Custom error code
            return
        }

        if (isScanning) {
            Log.d(TAG,"startScan(): Scan already in progress.Aborting")
            return
        }

        Log.d(TAG,"startScan(): Clearing previously discovered devices...")
        discoveredDevices.clear()

        // optionally setup scan filter
        var filters:  List<ScanFilter> = emptyList()
        if(serviceFilterUUID != null) {
            val scanFilter = ScanFilter.Builder()
                                       .setServiceUuid(ParcelUuid(serviceFilterUUID))
                                       .build()
            filters = listOf(scanFilter)
            Log.d(TAG,"startScan(): Adding ${filters.size} Filters to scan")
        }

        // Using aggressive scan settings for quick discovery in typical use case
        // Balanced is a good default: ScanSettings.SCAN_MODE_BALANCED
        Log.d(TAG,"startScan(): Starting BLE Scan...")
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY) // Use low latency for faster discovery
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
            .setNumOfMatches(ScanSettings.MATCH_NUM_ONE_ADVERTISEMENT) // Report each device once quickly
            .setReportDelay(0L) // Report immediately
            .build()

        currentScanProgress = 0
        //listener.onProgress(0, scanPeriodMillis / 1000, discoveredDevices.size)

        bluetoothLeScanner?.startScan(filters, settings, leScanCallback)
        isScanning = true
        Log.d(TAG,"startScan(): Scan started.")

        // Stop scan after scan period
        handler.run {
            postDelayed({
                if (isScanning) {
                    Log.d(TAG,"startScan(): Scan period completed, stopping scan")
                    stopScan()
                }
            }, scanPeriodMillis.toLong())

            // Progress update runnable
            post(progressUpdateRunnable)
        }

        Log.d(TAG,"startScan(): finished")
    }

    private val progressUpdateRunnable: Runnable = object : Runnable {
        override fun run() {
            Log.d(TAG,"progressUpdateRunnable.run(): called")

            if (isScanning && currentScanProgress < (scanPeriodMillis / 1000)) {
                currentScanProgress++
                listener.onProgress(currentScanProgress, scanPeriodMillis / 1000, discoveredDevices.size)
                handler.postDelayed(this, 1000) // Update every second
            }

            Log.d(TAG,"progressUpdateRunnable.run(): finished")
        }
    }


    @SuppressLint("MissingPermission") // Caller must ensure permissions
    fun stopScan() {
        Log.d(TAG,"stopScan(): called")

        if (!isScanning) {
            Log.d(TAG,"stopScan(): Scan not in progress or already stopped.")
            return
        }
        bluetoothLeScanner?.stopScan(leScanCallback)
        isScanning = false
        handler.removeCallbacks(progressUpdateRunnable) // Stop progress updates
        Log.d(TAG,"stopScan(): Scan stopped. Found ${discoveredDevices.size} devices.")
        listener.onScanFinished(discoveredDevices.size)

        Log.d(TAG,"stopScan(): finished")
    }

    private fun hasRequiredBluetoothPermissions(checkConnectPermission: Boolean = false): Boolean {
        Log.d(TAG,"hasRequiredBluetoothPermissions(): called")

        val requiredPermissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            requiredPermissions.add(Manifest.permission.BLUETOOTH_SCAN)
            if (checkConnectPermission) {
                requiredPermissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        } else {
            requiredPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION) // Needed for scan on older APIs
        }

        Log.d(TAG,"hasRequiredBluetoothPermissions(): requiredPermissions = $requiredPermissions")

        val result = requiredPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        Log.d(TAG,"hasRequiredBluetoothPermissions(): finished with $result")
        return result
    }

    fun registerReceivers() {
        Log.d(TAG,"registerReceivers(): called")

        // Register receivers to get changes on bluetooth or location services
        Log.d(TAG, "resume(): registering receivers for bluetooth")
        val bluetoothFilter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        context.registerReceiver(bluetoothStateReceiver, bluetoothFilter)

        Log.d(TAG, "resume(): registering receivers for location services")
        val locationFilter = IntentFilter().apply {
            addAction(LocationManager.PROVIDERS_CHANGED_ACTION)
            addAction(LocationManager.MODE_CHANGED_ACTION)
        }
        context.registerReceiver(locationStateReceiver, locationFilter)

        Log.d(TAG,"registerReceivers(): finished")
    }

    fun unregisterReceivers() {
        Log.d(TAG,"unregisterReceivers(): called")

        Log.d(TAG, "pause(): Unregistering receiver for bluetooth service changes")
        context.unregisterReceiver(bluetoothStateReceiver)

        Log.d(TAG, "pause(): Unregistering receiver for location services changes")
        context.unregisterReceiver(locationStateReceiver)

        Log.d(TAG,"unregisterReceivers(): finished")
    }

    // Call this from activities's onResume
    fun resume() {
        Log.d(TAG,"resume(): called")

        registerReceivers()

        Log.d(TAG,"resume(): finished")
    }


    // Call this from MainActivity's onPause
    @SuppressLint("MissingPermission") // Permissions should have been granted for prior operations
    fun pause() {
        Log.d(TAG,"pause(): called")
        if (isScanning) {
            Log.d(TAG,"pause(): BLE Scanner stopped scanning while paused.")
            stopScan() // Stop scanning when the activity is paused
        }

        Log.d(TAG,"pause(): Unregister any registered receivers.")
        unregisterReceivers()

        Log.d(TAG,"pause(): finished")
    }

    // Call this from MainActivity's onDestroy
    @SuppressLint("MissingPermission") // Permissions should have been granted for prior operations
    fun cleanup() {
        Log.d(TAG,"cleanup(): called")


        if (isScanning) {
            Log.d(TAG,"cleanup(): stopping the ongoing scan")
            bluetoothLeScanner?.stopScan(leScanCallback)
            isScanning = false
            handler.removeCallbacks(progressUpdateRunnable)
        }

        Log.d(TAG,"cleanup(): Disconnecting from bluetooth")
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null

        Log.d(TAG,"cleanup(): finished")
    }

    // wrapper
    fun init() {
        Log.d(TAG,"init(): called")

        // try to initialize bluetooth
        try {
            bluetoothAdapter = initBluetooth(context)
        } catch (e: BleNotSupportedException) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Bluetooth not supported on this device. Aborting.")
            throw e
        } catch (e: BleNotEnabledException) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Bluetooth is not enabled. Aborting.")
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "init(): Initialization of BleDeviceMgr failed. Unknown error: ${e.message}. Aborting.")
        }

        bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner
        if (bluetoothLeScanner == null) {
            Log.e(TAG,"init(): BLE Scanner not available. Aborting.")
            throw BleScannerNotAvailable("Bluetooth LE Scanner not available.")
        }

        Log.d(TAG,"init(): finished")
    }

    fun isBluetoothEnabled(): Boolean {
        return isBluetoothEnabled(this.context)
    }

    fun isLocationServicesEnabled(): Boolean {
        return isLocationServicesEnabled(this.context)
    }
}
