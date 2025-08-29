package com.example.bleexplorer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattService
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.bleexplorer.databinding.ActivityManageDeviceBinding
import com.example.blelibrary.BleCharacteristic
import java.util.ArrayList
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.blelibrary.BleDeviceManager
import com.example.blelibrary.BleParserRegistry
import com.example.blelibrary.BleService

class ActivityManageDevice : AppCompatActivity(), BleDeviceManager.BleDeviceEventsListener {

    companion object {
        const val TAG = "ActivityManageDevice"
        const val EXTRA_DEVICE_ADDRESS = "com.example.bleexplorer.DEVICE_ADDRESS"
        const val EXTRA_DEVICE_NAME = "com.example.bleexplorer.DEVICE_NAME"
    }

    private var deviceAddress: String? = null  // passed from the calling intent as an extra
    private var deviceName: String?    = null  // passed from the calling intent as an extra

    private var discoveredServices = ArrayList<BluetoothGattService>()
    private var selectedService:  BluetoothGattService? = null

    private var discoveredCharacteristic = ArrayList<BluetoothGattCharacteristic>()
    private var selectedCharacteristic: BluetoothGattCharacteristic? = null

    // adapters for listviews
    private lateinit var servicesAdapter: ServiceListAdapter
    private lateinit var characteristicsAdapter: CharacteristicListAdapter

    // Main BLE Device Manager
    private lateinit var bleDeviceManager: BleDeviceManager

    private lateinit var appPrefs: AppPreferences

    private lateinit var binding: ActivityManageDeviceBinding  // binding to access UI components without declaring them manually


    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(TAG,"onCreate(): called")

        super.onCreate(savedInstanceState)

        // Retrieve the device address from calling intent
        val receivedIntent = intent // or just 'intent' directly
        if (receivedIntent.hasExtra(EXTRA_DEVICE_ADDRESS)) {
            deviceAddress = receivedIntent.getStringExtra(EXTRA_DEVICE_ADDRESS)
            Log.d(TAG,"onCreate(): Received address $deviceAddress from calling intent!")
        } else {
            Log.e(TAG,"onCreate(): Error! Did not receive device address from calling intent!")
        }

        // Retrieve the device name from calling intent
        if (receivedIntent.hasExtra(EXTRA_DEVICE_NAME)) {
            deviceName    = receivedIntent.getStringExtra(EXTRA_DEVICE_NAME)
            Log.d(TAG,"onCreate(): Received name $deviceName from calling intent!")
        } else {
            Log.w(TAG,"onCreate(): Warning! Did not receive device name from calling intent!")
        }


        // initialize AppPreferences
        // needs to happen early, as UI and everything else depends on it
        Log.d(TAG, "onCreate(): Reading AppPreferences")
        appPrefs = AppPreferences(applicationContext)

        // initialize BLE Device Manager (should happen before setupUI as the bleDeviceManager is used by the list adapter)
        Log.d(TAG,"onCreate(): initializing bleDeviceManager")
        initializeBluetooth()

        // Setup UI once
        Log.d(TAG,"onCreate(): setting up UI (one time)")
        setupUI()



        // update UI to bring it in sync
        Log.d(TAG,"onCreate(): updating UI")
        updateUI()

        Log.d(TAG,"onCreate(): finished")
    }

    private fun initializeBluetooth() {
        Log.d(TAG,"initializeBluetooth(): called")

        Log.d(TAG, "Initializing bleDeviceManager")
        var bleDeviceManagerInitialized = false
        bleDeviceManager = BleDeviceManager(applicationContext, this)
        try {
            bleDeviceManager.init()
            bleDeviceManagerInitialized = true
        } catch (e: Exception) {
            val message = "initializeBluetooth(): Bluetooth initialization failed with '${e.message}'"
            Log.e(TAG, message, e)
            showToast(message)
        }

        if(bleDeviceManagerInitialized) {
            Log.d(TAG, "initializeBluetooth(): Bluetooth initialization succeeded! Connecting to device")
            try {
                bleDeviceManager.connectToDevice(deviceAddress!!)
                val message = "Connecting to device succeeded"
                Log.d(TAG, "initializeBluetooth(): $message")
                showToast(message)
            } catch (e: Exception) {
                val message = "Connecting to device failed with '${e.message}'"
                Log.e(TAG, "initializeBluetooth(): $message", e)
                showToast(message)
            }
        }

        Log.d(TAG,"initializeBluetooth(): finished")
    }

    @SuppressLint("SetTextI18n")
    private fun updateUI() {
        Log.d(TAG,"updateUI(): called")

        // set title of app bar to name of device
        Log.d(TAG,"updateUI(): setting title of app bar to $deviceName")
        supportActionBar?.title = deviceName ?: "Unknown Device ($deviceAddress)"

        Log.d(TAG,"updateUI(): setting characteristics Label")
        binding.characteristicsListLabel.text = "Characteristics:"
        if (selectedService != null) {
            val serviceName = BleService.getSafeName(selectedService!!.uuid)
            binding.characteristicsListLabel.text ="Characteristics of $serviceName:"
        }

        Log.d(TAG,"updateUI(): finished")
    }

    @SuppressLint("SetTextI18n")
    private fun setupUI() {
        Log.d(TAG,"setupUI(): called")

        Log.d(TAG,"setupUI(): inflating UI")
        binding = ActivityManageDeviceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // setup action bar
        Log.d(TAG,"setupUI(): Setting up action bar")
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)


        // setup Listview Adapters
        Log.d(TAG,"setupUI(): assigning list adapters")
        servicesAdapter = ServiceListAdapter(this, discoveredServices)
        binding.servicesListView.adapter = servicesAdapter

        characteristicsAdapter = CharacteristicListAdapter(this, discoveredCharacteristic, bleDeviceManager)
        binding.characteristicsListView.adapter = characteristicsAdapter

        // setup listeners
        Log.d(TAG,"setupUI(): Adding click listener for service list")
        binding.servicesListView.setOnItemClickListener { _, _, position, _ ->
            Log.d(TAG,"Listener() for service list: called")

            selectedService = servicesAdapter.getItem(position)


            if (selectedService == null) { // getItem can return null
                Log.w(TAG, "Listener() for service list: No service found at position $position")
                servicesAdapter.setSelectedPosition(-1)
                return@setOnItemClickListener
            }

            // mark item in adapter as selected
            servicesAdapter.setSelectedPosition(position)

            Log.d(TAG, "Listener() for service list: selected service is '${selectedService!!.uuid}'")

            // refresh list of characteristics fitting to service
            Log.d(TAG, "Listener() for service list: Refreshing list of ${selectedService!!.characteristics.size} characteristics")
            refreshDiscoveredCharacteristics()

            Log.d(TAG, "Listener() for service list: Update UI")
            updateUI()

            Log.d(TAG,"Listener() for service list: finished")
        }

        Log.d(TAG,"setupUI(): Adding click listener for characteristic list")
        binding.characteristicsListView.setOnItemClickListener { _, _, position, _ ->
            Log.d(TAG,"Listener() for characteristics list: called")

            if(selectedService == null) {
                Log.w(TAG, "Listener() for characteristics list: selectedService is null. Aborting")
                return@setOnItemClickListener
            }

            selectedCharacteristic = characteristicsAdapter.getItem(position)
            if (selectedCharacteristic == null) { // getItem can return null
                Log.w(TAG, "Listener() for characteristics list: No characteristics found at position $position")
                return@setOnItemClickListener
            }

            val selectedCharacteristicName = BleCharacteristic.getSafeName(selectedCharacteristic!!.uuid)
            Log.d(TAG, "Listener() for characteristics list: selected characteristic '$selectedCharacteristicName'")

            Log.d(TAG, "Listener() for characteristics list: Trying to read characteristics '$selectedCharacteristicName'")
            try {
                bleDeviceManager.readCharacteristic(selectedService!!.uuid, selectedCharacteristic!!.uuid)
                Log.e(TAG, "Listener() for characteristics list: Reading characteristic '$selectedCharacteristicName' succeeded")
            } catch (e: Exception) {
                Log.e(TAG, "Listener() for characteristics list: Error reading characteristic '$selectedCharacteristicName'", e)
                showToast("Error reading characteristic '$selectedCharacteristicName'")
            }

            Log.d(TAG, "Listener() for characteristics list: Trying to subscribe to characteristics '$selectedCharacteristicName'")
            try {
                bleDeviceManager.setCharacteristicNotification(selectedService!!.uuid, selectedCharacteristic!!.uuid, true)
                Log.e(TAG, "Listener() for characteristics list: Subscribing characteristic '$selectedCharacteristicName' succeeded")
            } catch (e: Exception) {
                Log.e(TAG, "Listener() for characteristics list: Error subscribing characteristic '$selectedCharacteristicName'", e)
                showToast("Error subscribing characteristic '$selectedCharacteristicName'")
            }

            Log.d(TAG,"Listener() for characteristics list: finished")
        }

        Log.d(TAG,"setupUI(): finished")
    }

    private fun refreshDiscoveredCharacteristics() {
        Log.d(TAG,"refreshDiscoveredCharacteristics(): called")
        discoveredCharacteristic.clear()

        selectedService?.characteristics?.forEach { characteristic ->
            val bleCharacteristic = BleCharacteristic.fromUUIDString(characteristic.uuid.toString())

            if(appPrefs.filterUnknown && bleCharacteristic == null)
                Log.d(TAG,"refreshDiscoveredCharacteristics(): skipping unknown characteristic ${characteristic.uuid}")
            else {
                Log.d(TAG,"refreshDiscoveredCharacteristics(): skipping unknown characteristic 'bleCharacteristic'")
                discoveredCharacteristic.add(characteristic)
            }
        }
        characteristicsAdapter.notifyDataSetChanged()

        Log.d(TAG,"refreshDiscoveredCharacteristics(): finished")
    }
    private fun appendToDataField(newText: String) {
        Log.d(TAG,"appendToDataField(): called")

        binding.dataField.append(newText) // Append the new text to the existing content

        // Automatically scroll the ScrollView to the bottom to show the latest text
        binding.dataScrollView.post { // Use post to ensure the append has been processed and layout updated
            Log.d(TAG,"appendToDataField(): enforcing layout is updated")
            binding.dataScrollView.fullScroll(View.FOCUS_DOWN)
        }

        Log.d(TAG,"appendToDataField(): finished")
    }

    //
    // convenience functions to show/hide certain groups of UI elements
    //
    fun showToast(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    // event handler for "back" or "up" arrow in action bar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        Log.d(TAG,"onOptionsItemSelected(): called")

        val result = when (item.itemId) {
            android.R.id.home -> {
                Log.d(TAG,"onOptionsItemSelected(): going back")
                onBackPressedDispatcher.onBackPressed()
                // finish() // Alternatively, you can just finish the current activity
                true
            }
            else -> super.onOptionsItemSelected(item)
        }

        Log.d(TAG,"onOptionsItemSelected(): finished")
        return result
    }

    @SuppressLint("MissingPermission")
    override fun onConnectionStateChanged(deviceName: String?, connected: Boolean) {
        Log.d(TAG,"onConnectionStateChanged(): called")

        runOnUiThread {
            Log.d(TAG,"onConnectionStateChanged(): displaying toast")

            val message = if (connected)
                    "Successfully connected to $deviceName via listener"
                else
                    "Disconnected from $deviceName via listener"

            Log.i(TAG, message)
            showToast(message)
        }

        Log.d(TAG,"onConnectionStateChanged(): finished")
    }

    override fun onServicesDiscovered(services: List<BluetoothGattService>) {
        Log.d(TAG,"onServicesDiscovered(): called")

        runOnUiThread {
            Log.i(TAG, "onServicesDiscovered(): Received ${services.size} services.")

            // copy each entry in services to discovered services and inform adapter
            // if we filter unknown, then remove these first
            discoveredServices.clear()
            if(appPrefs.filterUnknown)
                discoveredServices.addAll(services.filter { service -> BleService.fromUUID(service.uuid) != null })
            else
                discoveredServices.addAll(services)

            servicesAdapter.notifyDataSetChanged()

            if (services.isEmpty()){
                Log.w(TAG, "onServicesDiscovered(): Received an empty list of services. Adding placeholder")
                // TODO: show a label like "No services discovered"
            }
        }

        Log.d(TAG,"onServicesDiscovered(): finished")
    }

    override fun onDataReceived(characteristicUuid: UUID, data: ByteArray) {
        Log.d(TAG,"onDataReceived(): called")

        runOnUiThread {
            val characteristicName = BleCharacteristic.getSafeName(characteristicUuid)
            val characteristicUuidStr = characteristicUuid.toString()

            // Parse data with parser matching characteristics
            var dataStr: String
            val parser = BleParserRegistry.getParserForUUID(characteristicUuidStr)
            val parserName = parser.getParserName()
            Log.d(TAG, "onDataReceived(): Parsing '$characteristicName' with $parserName")
            parser.parse(data)
            dataStr = parser.getParsedDataStr()

            val currentDate = Date()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
            val dateTimeStr =  sdf.format(currentDate)
            appendToDataField("\n+$dateTimeStr: $characteristicName = $dataStr")
            Log.i(TAG, "onDataReceived(): Data received via listener from '$characteristicName': ${data.joinToString()}")
            Log.i(TAG, "onDataReceived(): Parsed as: $dataStr")
        }

        Log.d(TAG,"onDataReceived(): finished")
    }

    //
    // Livecycle hooks for app (call Livecycle Hooks of FTMS Manager)
    //
    override fun onPause() {
        Log.d(TAG,"onPause(): called")

        super.onPause()
        Log.d(TAG, "onPause(): pausing bleDeviceManager")
        bleDeviceManager.pause()

        Log.d(TAG,"onPause(): finished")
    }

    override fun onResume() {
        Log.d(TAG,"onResume(): called")

        super.onResume()

        Log.d(TAG,"onResume(): resuming bleDeviceManager")
        bleDeviceManager.resume()

        Log.d(TAG,"onResume(): finished")
    }

    override fun onDestroy() {
        Log.d(TAG,"onDestroy(): called")

        super.onDestroy()
        Log.d(TAG,"onDestroy(): cleaning up BLE Device Manager")
        bleDeviceManager.cleanup()

        Log.d(TAG,"onDestroy(): finished")
    }
}
