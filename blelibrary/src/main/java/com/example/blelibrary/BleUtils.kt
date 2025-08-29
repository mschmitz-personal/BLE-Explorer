package com.example.blelibrary

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import android.location.LocationManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.location.LocationManagerCompat



const val TAG = "BleUtils"

fun getMissingPermissions(context: Context): List<String> {
    Log.d(TAG, "getMissingPermissions(): called")

    val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
    }

    val missingPermissions = requiredPermissions.filter {
        ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
    }

    Log.d(TAG, "getMissingPermissions(): ${missingPermissions.size} permissions missing: $missingPermissions")

    Log.d(TAG, "getMissingPermissions(): finished")
    return missingPermissions
}


fun initBluetooth(context: Context): BluetoothAdapter {
    Log.d(TAG, "initBluetooth(): called")

    if (!isBluetoothEnabled(context)) {
        Log.d(TAG, "initBluetooth(): Throwing 'Bluetooth is not enabled.' exception")
        throw BleNotEnabledException("Bluetooth is not enabled. Please enable Bluetooth.")
    }

    val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager?
    val bluetoothAdapter = bluetoothManager?.adapter

    Log.d(TAG, "initBluetooth(): finished successfully")
    return bluetoothAdapter!!  // isBluetoothEnabled already checked that it exists
}

fun isBluetoothEnabled(context: Context): Boolean {
    Log.d(TAG, "isBluetoothEnabled(): called")

    val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager?
    val bluetoothAdapter = bluetoothManager?.adapter
    if (bluetoothAdapter == null) {
        Log.d(TAG, "initBluetooth(): Bluetooth does not appear to be supported on this device.")
        return false
    }

    if (!bluetoothAdapter.isEnabled) {
        Log.d(TAG, "initBluetooth(): Bluetooth is not enabled.")
        return false
    }

    Log.d(TAG, "isBluetoothEnabled(): finished with result true")
    return true
}

fun isLocationServicesEnabled(context: Context): Boolean {
    Log.d(TAG, "isLocationServicesEnabled(): called")

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    val result = LocationManagerCompat.isLocationEnabled(locationManager)

    Log.d(TAG, "isLocationServicesEnabled(): finished with result $result")
    return result
}


