// StarterActivity.kt
package com.example.bleexplorer // Your package name

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Html
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.bleexplorer.databinding.ActivityScanForDevicesBinding
import com.example.blelibrary.BleScanner
import com.example.blelibrary.BleService
import com.example.blelibrary.getMissingPermissions
import com.example.blelibrary.isBluetoothEnabled
import com.example.blelibrary.isLocationServicesEnabled
import java.util.ArrayList

class ActivityScanForDevices : AppCompatActivity(), BleScanner.BleScannerEventListener {
    private companion object {
        const val TAG = "ActivityScanForDevices"
    }

    // BLE Scanner instance to coordinate the scanning
    private lateinit var bleScanner: BleScanner

    // class local variables
    private val scanPeriodSeconds: Int = 30 // Scan period in seconds
    private val discoveredDevices = ArrayList<BluetoothDevice>()
    private lateinit var deviceListAdapter: DeviceListAdapter
    private lateinit var appPrefs: AppPreferences
    private lateinit var binding: ActivityScanForDevicesBinding  // binding to access UI components without declaring them manually

    // Launchers used to prompt user to grant permissions or enable system services
    private val enableBluetoothLauncher          = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->  updateUI() }
    private val enableLocationServicesLauncher   = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result -> updateUI() }
    private val requestBlePermissionsLauncher    = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions -> updateUI() }

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(TAG, "onCreate(): called")

        super.onCreate(savedInstanceState)

        // initialize AppPreferences
        // needs to happen early, as UI and everything else depends on it
        Log.d(TAG, "onCreate(): Reading AppPreferences")
        appPrefs = AppPreferences(applicationContext)

        // create BleScanner object
        // Note: We create it here onCreate, so the broadcast receivers can be registered
        // but bluetooth gets explicitly initialized only later on startScanning, when we are sure permissions etc are ok
        bleScanner = BleScanner(applicationContext, this)

        // initialize UI components
        Log.d(TAG, "onCreate(): setting up UI (one time)")
        setupUI()
        updateUI()

        Log.d(TAG, "onCreate(): finished")
    }

    override fun onResume() {
        Log.d(TAG, "onResume(): called")
        super.onResume()

        if(!this::bleScanner.isInitialized) {
            // tell ble scanner it will resume its activities
            // This will prompt te bleScanner to register its receivers again
            Log.d(TAG, "onPause(): calling BleScanner to resume")
            bleScanner.resume()
        }

        Log.d(TAG, "onResume(): updating UI")
        updateUI()

        Log.d(TAG, "onResume(): finished")
    }

    override fun onPause() {
        Log.d(TAG, "onPause(): called")
        super.onPause()

        if(!this::bleScanner.isInitialized) {
            // tell ble scanner it will pause activities
            // This will prompt the ble scanner to unregister the receivers
            // Unregister receivers to avoid leaks and processing when activity is not active
            Log.d(TAG, "onPause(): calling BleScanner to pause")
            bleScanner.pause()
        }

        Log.d(TAG, "onPause(): finished")
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy(): called")
        super.onDestroy()

        if (this::bleScanner.isInitialized) {
            Log.d(TAG, "onDestroy(): calling BleScanner to cleanup")
            bleScanner.cleanup()
        }
        Log.d(TAG, "onDestroy(): finished")
    }

    @SuppressLint("MissingPermission")
    private fun setupUI() {
        Log.d(TAG, "setupUI(): called")

        // Inflate the layout using View Binding
        Log.d(TAG, "setupUI(): Inflating layout")
        binding = ActivityScanForDevicesBinding.inflate(layoutInflater)
        setContentView(binding.root) // Set the root of the binding as the content view

        // Text for description (contains HTML)
        Log.d(TAG, "setupUI(): setting the description text")
        val htmlString = """
            <b>BLE Explorer</b> is a little application with two purposes.
            <p>
            First, it is a demo and testing ground for the usage of the BleLibrary,
            an Android library for scanning and communicating with Bluetooth Low Energy (BLE)
            devices. 
            <p>
            Second, it is a low level tool (not necessarily for end users)
            to actually scan and explore the data exposed by BLE devices in your environment.
            """.trimIndent().replace("\n", " ")
        binding.appDescriptionTextView.text = Html.fromHtml(htmlString, Html.FROM_HTML_MODE_LEGACY)


        // initialize UI components
        Log.d(TAG, "setupUI(): adding adapter to ListView")
        deviceListAdapter = DeviceListAdapter(this, discoveredDevices)
        binding.devicesListView.adapter = deviceListAdapter

        // Set the toolbar as the action bar
        Log.d(TAG, "setupUI(): Setup ActionBar")
        setSupportActionBar(binding.toolbar)


        // setup dropdown for filtering on a service
        Log.d(TAG, "setupUI(): adding adapter to show ${BleService.entries.size} services to filter on")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            BleService.entries.toList().sortedBy { it.displayName }
        )
        binding.filterServiceAutoCompleteTextView.setAdapter(adapter)

        // setup listeners
        Log.d(TAG, "setupUI(): adding click listener for prompting to enable bluetooth button")
        binding.bluetoothPromptButton.setOnClickListener {
            Log.d(TAG, "Listener() for promptEnableBluetoothButton: called")

            Log.d(TAG, "Listener() for promptPermissionsButton: asking to enable bluetooth")
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            enableBluetoothLauncher.launch(enableBtIntent)

            Log.d(TAG, "Listener() for promptEnableBluetoothButton: finished")
        }

        Log.d(TAG, "setupUI(): adding click listener for prompting to enable location services button")
        binding.locationServicesPromptButton.setOnClickListener {
            Log.d(TAG, "Listener() for promptEnableLocationServicesButton: called")

            Log.d(TAG, "Listener() for promptPermissionsButton: asking to enable location services")
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            enableLocationServicesLauncher.launch(intent)

            Log.d(TAG, "Listener() for promptEnableLocationServicesButton: finished")
        }

        Log.d(TAG, "setupUI(): adding click listener for prompting for permissions button")
        binding.permissionsPromptButton.setOnClickListener {
            Log.d(TAG, "Listener() for promptPermissionsButton: called")

            Log.d(TAG, "Listener() for promptPermissionsButton: asking for permissions")
            val missingPermissions = getMissingPermissions(this)
            requestBlePermissionsLauncher.launch(missingPermissions.toTypedArray())

            Log.d(TAG, "Listener() for promptPermissionsButton: finished")
        }

        Log.d(TAG, "setupUI(): adding click listener for start button")
        binding.startButton.setOnClickListener {
            Log.d(TAG, "Listener() for startButton: called")

            Log.d(TAG, "Listener() for startButton: starting scan")
            startScanning()

            Log.d(TAG, "Listener() for startButton: called")
        }

        Log.d(TAG, "setupUI(): adding click listener for device list")
        binding.devicesListView.setOnItemClickListener { _, _, position, _ ->
            Log.d(TAG, "Listener() for device list: called")

            val selectedDevice = deviceListAdapter.getItem(position)
            if (selectedDevice == null) { // getItem can return null
                Log.w(TAG, "Listener() for device list: No device found at position $position")
                return@setOnItemClickListener
            }
            Log.d(TAG, "Listener() for device list: ListView item clicked for device: ${selectedDevice.address}")


            // stop the scanner to avoid interfering in background with new intent
            Log.d(TAG, "Listener() for device list: interrupting any currently running scan")
            stopScanning()

            // go to main page (pass the address as an "extra" to the intent)
            Log.d(TAG, "Listener() for device list: opening ActivityManageDevice")
            val intent = Intent(this, ActivityManageDevice::class.java)
            intent.putExtra(ActivityManageDevice.EXTRA_DEVICE_ADDRESS, selectedDevice.address)
            intent.putExtra(ActivityManageDevice.EXTRA_DEVICE_NAME,    selectedDevice.name)
            startActivity(intent)

            Log.d(TAG, "Listener() for device list: finished")
        }

        Log.d(TAG, "setupUI(): adding listener for 'launch on startup'")
        binding.filterUnknownSwitch.setOnCheckedChangeListener { _, isChecked ->
            Log.d(TAG, "Listener() of launch on startup: called")
            appPrefs.filterUnknown = isChecked

            Log.d(TAG, "Listener() for device list: interrupting any currently running scan")
            stopScanning()

            Log.d(TAG, "Listener() of launch on startup: finished")
        }

        // Set an item click listener to handle selection of service filter
        Log.d(TAG, "setupUI(): adding listener for filter services dropdown")
        binding.filterServiceAutoCompleteTextView.setOnItemClickListener { parent, view, position, id ->
            val bleService = parent.getItemAtPosition(position) as BleService

            Log.d(TAG, "Listener() of service dropdown: Service '$bleService' (${bleService.getUUIDString()}) selected")
            appPrefs.filterService = bleService

            Log.d(TAG, "Listener() for device list: interrupting any currently running scan")
            stopScanning()

            updateUI()
        }

        Log.d(TAG, "setupUI(): finished")
    }

    @SuppressLint("SetTextI18n")
    private fun updateUI()   {
        Log.d(TAG, "updateUI(): called")


        // bluetooth text and button
        Log.d(TAG, "updateUI(): deciding on bluetooth button and text")
        binding.bluetoothPromptButton.visibility    = View.VISIBLE
        binding.bluetoothTextView.visibility        = View.VISIBLE
        if (!isBluetoothEnabled(this)) {
            binding.bluetoothPromptButton.isEnabled  = true
            binding.bluetoothTextView.text = "First and most basic, Bluetooth needs to be running. Please enable and come back here!"
        } else {
            binding.bluetoothPromptButton.isEnabled  = false
            binding.bluetoothTextView.text = "Great! Bluetooth appears to be up and running."
        }

        // location services text and button
        Log.d(TAG, "updateUI(): deciding on enable location services button and text")
        binding.locationServicesPromptButton.visibility    = View.VISIBLE
        binding.locationServicesTextView.visibility        = View.VISIBLE
        if (!isLocationServicesEnabled(this)) {
            binding.locationServicesPromptButton.isEnabled  = true
            binding.locationServicesTextView.text = "Second particularly for scanning we need Location Services. Please enable and come back here!"
        } else {
            binding.locationServicesPromptButton.isEnabled  = false
            binding.locationServicesTextView.text = "Great! Location Services appear to be up and running."
        }

        // permission text and button
        Log.d(TAG, "updateUI(): deciding on enable bluetooth button and text")
        val missingPermissions = getMissingPermissions(this)
        binding.permissionsPromptButton.visibility = View.VISIBLE
        binding.permissionsTextView.visibility     = View.VISIBLE
        if (missingPermissions.isNotEmpty()) {
            binding.permissionsPromptButton.isEnabled  = true
            binding.permissionsTextView.text = "In order for BleExplorer to scan for devices we need permission to access bluetooth. Please enable!"
        } else {
            binding.permissionsPromptButton.isEnabled  = false
            binding.permissionsTextView.text = "Great! We have permission to access bluetooth."
        }

        // Now that we have sufficient permission the start button and device list can be visible
        Log.d(TAG, "updateUI(): making the start button and device list visible")
        binding.devicesListLabel.visibility = View.VISIBLE
        binding.devicesListView.visibility = View.VISIBLE
        binding.startButton.visibility = View.VISIBLE

        // start button is enabled, if we are not scanning right now
        binding.startButton.isEnabled =
            (!this::bleScanner.isInitialized || !bleScanner.isScanning) &&  // either we have no scanner yet, or it is not scanning
            missingPermissions.isEmpty() &&
            isBluetoothEnabled(this) &&
            isLocationServicesEnabled(this)

        Log.d(TAG, "updateUI(): start button enabled = binding.startButton.isEnabled")

        // update filterUnknownSwitch
        binding.filterUnknownLayout.visibility = View.VISIBLE
        Log.d(TAG, "updateUI(): setting 'filter unknown' to ${appPrefs.filterUnknown}")
        binding.filterUnknownSwitch.isChecked = appPrefs.filterUnknown

        // update filter service dropdown
        binding.filterServiceLayout.visibility = View.VISIBLE
        Log.d(TAG, "updateUI(): setting 'filter service' to ${appPrefs.filterService}")
        binding.filterServiceAutoCompleteTextView.setText(appPrefs.filterService.toString(), false)

        Log.d(TAG, "updateUI(): finished")
    }


    private fun startScanning() {
        Log.d(TAG, "startScanning(): called")

        Log.d(TAG, "startScanning(): initializing BLE Scanner")
        try {
            bleScanner.init()
        } catch (e: Exception) {
            Log.e(TAG, "startScanning(): Initialization of BleScanner failed. ${e.message}")
            Toast.makeText(this, "initialization of Bluetooth Scanner failed", Toast.LENGTH_LONG).show()
            return
        }
        Log.d(TAG, "startScanning(): Bluetooth initialization successful")


        Log.d(TAG, "startScanning(): Starting scan via BleScanner.")

        // clear devices discovered so far and clear display
        discoveredDevices.clear()
        deviceListAdapter.notifyDataSetChanged()


        if( appPrefs.filterService == BleService.ANY_SERVICE) {
            Log.d(TAG, "startScanning(): starting scan without specific filter on service")
            bleScanner.startScan(scanPeriodSeconds)
        }
        else {
            Log.d(TAG, "startScanning(): starting scan with filter on service '${appPrefs.filterService}'")
            bleScanner.startScan(scanPeriodSeconds, appPrefs.filterService.getUUID())
        }

        updateUI()

        Log.d(TAG, "startScanning(): finished")
    }

    private fun stopScanning() {
        Log.d(TAG, "stopScanning(): called")

        Log.d(TAG, "startScanning(): stopping scan")
        bleScanner.stopScan()
        updateUI()

        Log.d(TAG, "stopScanning(): finished")
    }

    //
    // --- BleScanner.BleScannerEventsListener Implementation ---
    //
    @SuppressLint("MissingPermission")
    override fun onDeviceFound(device: BluetoothDevice, deviceName: String, deviceAddress: String) {
        runOnUiThread {
            Log.d(TAG, "onDeviceFound(): called")
            if (discoveredDevices.none { it.address == device.address }) {


                if(device.name.isNullOrEmpty() && appPrefs.filterUnknown) {
                    Log.d(TAG, "onDeviceFound(): Device discovered via listener at $deviceAddress is unknown, skipping")
                } else {
                    Log.d(TAG, "onDeviceFound(): Device discovered via listener '$deviceName' at $deviceAddress")
                    discoveredDevices.add(device)
                    deviceListAdapter.notifyDataSetChanged()
                }
            }
            Log.d(TAG, "onDeviceFound(): finished")
        }
    }

    override fun onScanFinished(deviceCount: Int) {
        runOnUiThread {
            Log.d(TAG, "onScanFinished(): called")
            val message = if (deviceCount == 0)
                    "Scan finished. No devices Found!"
                else
                    "Scan finished. Kept ${discoveredDevices.size} devices (found $deviceCount, ${deviceCount-discoveredDevices.size} unknown)"

            binding.devicesListLabel.text = message
            Log.d(TAG, "onScanFinished(): $message")
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()

            updateUI()
            Log.d(TAG, "onScanFinished(): finished")
        }
    }

    override fun onScanFailed(errorCode: Int, errorText: String) {
        runOnUiThread {
            Log.d(TAG, "onScanFailed(): called")
            val message = if (errorText != "")
                    errorText
                else
                    "Scan failed. Error: $errorCode"

            binding.devicesListLabel.text = message
            Log.w(TAG, "onScanFailed(): $message")
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()

            updateUI()
            Log.d(TAG, "onScanFailed(): finished")
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onProgress(secondsScanned: Int, scanPeriodSeconds: Int, noDevicesFound: Int) {
        runOnUiThread {
            Log.d(TAG, "onProgress(): called")
            Log.d(TAG, "onProgress(): updating device list label to show progress ($secondsScanned/$scanPeriodSeconds s)")
            binding.devicesListLabel.text = "Scanning for devices ($secondsScanned/$scanPeriodSeconds s) ..."
            Log.d(TAG, "onProgress(): finished")
        }
    }

    override fun onBluetoothStateChanged() {
        runOnUiThread {
            Log.d(TAG, "onBluetoothStateChanged(): called")
            updateUI()
            Log.d(TAG, "onBluetoothStateChanged(): finished")
        }
    }

    override fun onLocationServicesStateChanged() {
        runOnUiThread {
            Log.d(TAG, "onLocationServicesStateChanged(): called")
            updateUI()
            Log.d(TAG, "onLocationServicesStateChanged(): finished")
        }
    }

    override fun onPermissionsChanged() {
        runOnUiThread {
            Log.d(TAG, "onPermissionsChanged(): called")
            updateUI()
            Log.d(TAG, "onPermissionsChanged(): finished")
        }
    }
}