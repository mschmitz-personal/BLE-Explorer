package com.example.blelibrary

import java.util.UUID

enum class BleService (val uuid: String, val displayName: String) {
    ANY_SERVICE                        ("00000000-0000-0000-0000-000000000000"," Any Service"),   // dirty hack, used in drops downs, note the blank in front to effect sorting
    GENERIC_ACCESS                     ("00001800-0000-1000-8000-00805f9b34fb","Generic Access"),
    GENERIC_ATTRIBUTE                  ("00001801-0000-1000-8000-00805f9b34fb","Generic Attribute"),
    IMMEDIATE_ALERT                    ("00001802-0000-1000-8000-00805f9b34fb","Immediate Alert"),
    LINK_LOSS                          ("00001803-0000-1000-8000-00805f9b34fb","Link Loss"),
    TX_POWER                           ("00001804-0000-1000-8000-00805f9b34fb","Tx Power"),
    CURRENT_TIME_SERVICE               ("00001805-0000-1000-8000-00805f9b34fb","Current Time Service"),
    REFERENCE_TIME_UPDATE_SERVICE      ("00001806-0000-1000-8000-00805f9b34fb","Reference Time Update Service"),
    NEXT_DST_CHANGE_SERVICE            ("00001807-0000-1000-8000-00805f9b34fb","Next DST Change Service"),
    GLUCOSE                            ("00001808-0000-1000-8000-00805f9b34fb","Glucose"),
    HEALTH_THERMOMETER                 ("00001809-0000-1000-8000-00805f9b34fb","Health Thermometer"),
    DEVICE_INFORMATION                 ("0000180a-0000-1000-8000-00805f9b34fb","Device Information"),
    HEART_RATE                         ("0000180d-0000-1000-8000-00805f9b34fb","Heart Rate"),
    PHONE_ALERT_STATUS_SERVICE         ("0000180e-0000-1000-8000-00805f9b34fb","Phone Alert Status Service"),
    BATTERY_SERVICE                    ("0000180f-0000-1000-8000-00805f9b34fb","Battery Service"),
    BLOOD_PRESSURE                     ("00001810-0000-1000-8000-00805f9b34fb","Blood Pressure"),
    ALERT_NOTIFICATION_SERVICE         ("00001811-0000-1000-8000-00805f9b34fb","Alert Notification Service"),
    HUMAN_INTERFACE_DEVICE             ("00001812-0000-1000-8000-00805f9b34fb","Human Interface Device"),
    SCAN_PARAMETERS                    ("00001813-0000-1000-8000-00805f9b34fb","Scan Parameters"),
    RUNNING_SPEED_AND_CADENCE          ("00001814-0000-1000-8000-00805f9b34fb","Running Speed and Cadence"),
    AUTOMATION_IO                      ("00001815-0000-1000-8000-00805f9b34fb","Automation IO"),
    CYCLING_SPEED_AND_CADENCE          ("00001816-0000-1000-8000-00805f9b34fb","Cycling Speed and Cadence"),
    CYCLING_POWER                      ("00001818-0000-1000-8000-00805f9b34fb","Cycling Power"),
    LOCATION_AND_NAVIGATION            ("00001819-0000-1000-8000-00805f9b34fb","Location and Navigation"),
    ENVIRONMENTAL_SENSING              ("0000181a-0000-1000-8000-00805f9b34fb","Environmental Sensing"),
    BODY_COMPOSITION                   ("0000181b-0000-1000-8000-00805f9b34fb","Body Composition"),
    USER_DATA                          ("0000181c-0000-1000-8000-00805f9b34fb","User Data"),
    WEIGHT_SCALE                       ("0000181d-0000-1000-8000-00805f9b34fb","Weight Scale"),
    BOND_MANAGEMENT_SERVICE            ("0000181e-0000-1000-8000-00805f9b34fb","Bond Management Service"),
    CONTINUOUS_GLUCOSE_MONITORING      ("0000181f-0000-1000-8000-00805f9b34fb","Continuous Glucose Monitoring"),
    INTERNET_PROTOCOL_SUPPORT_SERVICE  ("00001820-0000-1000-8000-00805f9b34fb","Internet Protocol Support Service"),
    INDOOR_POSITIONING                 ("00001821-0000-1000-8000-00805f9b34fb","Indoor Positioning"),
    PULSE_OXIMETER_SERVICE             ("00001822-0000-1000-8000-00805f9b34fb","Pulse Oximeter Service"),
    HTTP_PROXY                         ("00001823-0000-1000-8000-00805f9b34fb","HTTP Proxy"),
    TRANSPORT_DISCOVERY                ("00001824-0000-1000-8000-00805f9b34fb","Transport Discovery"),
    OBJECT_TRANSFER_SERVICE            ("00001825-0000-1000-8000-00805f9b34fb","Object Transfer Service"),
    FITNESS_MACHINE                    ("00001826-0000-1000-8000-00805f9b34fb","Fitness Machine"),
    MESH_PROVISIONING_SERVICE          ("00001827-0000-1000-8000-00805f9b34fb","Mesh Provisioning Service"),
    MESH_PROXY_SERVICE                 ("00001828-0000-1000-8000-00805f9b34fb","Mesh Proxy Service"),
    RECONNECTION_CONFIGURATION         ("00001829-0000-1000-8000-00805f9b34fb","Reconnection Configuration");

    override fun toString(): String {
        return displayName
    }

    fun getUUIDString(): String { return uuid }
    fun getUUID(): UUID { return UUID.fromString(uuid) }

    fun getName(): String { return name }

    companion object {
        fun fromUUIDString(uuidString: String): BleService? {
            return BleService.values().find { it.uuid.equals(uuidString, ignoreCase = true) }
        }

        fun fromName(name: String?): BleService? {
            return BleService.values().find { it.name.equals(name, ignoreCase = true) }
        }

        fun fromDisplayName(displayName: String?): BleService? {
            return BleService.values().find { it.displayName.equals(displayName, ignoreCase = true) }
        }

        fun fromUUID(uuid: UUID): BleService? {
            return BleService.values().find { it.uuid.equals(uuid.toString(), ignoreCase = true) }
        }

        fun getSafeName(uuidString: String): String {
            val bleService = BleService.fromUUIDString(uuidString.lowercase())
            val serviceName = bleService?.displayName ?: "Unknown Service '${uuidString}'"
            return serviceName
        }

        fun getSafeName(uuid: UUID): String {
            return getSafeName(uuid.toString())
        }
    }
}

enum class BleCharacteristic (val uuid: String, val displayName: String) {
    ANY_CHARACTERISTIC                           ("00000000-0000-0000-0000-000000000000"," Any Characteristic"),   // dirty hack, used in drops downs, note the blank in front to effect sorting
    DEVICE_NAME                                  ("00002a00-0000-1000-8000-00805f9b34fb","Device Name"),
    APPEARANCE                                   ("00002a01-0000-1000-8000-00805f9b34fb","Appearance"),
    PERIPHERAL_PRIVACY_FLAG                      ("00002a02-0000-1000-8000-00805f9b34fb","Peripheral Privacy Flag"),
    RECONNECTION_ADDRESS                         ("00002a03-0000-1000-8000-00805f9b34fb","Reconnection Address"),
    PERIPHERAL_PREFERRED_CONNECTION_PARAMETERS   ("00002a04-0000-1000-8000-00805f9b34fb","Peripheral Preferred Connection Parameters"),
    SERVICE_CHANGED                              ("00002a05-0000-1000-8000-00805f9b34fb","Service Changed"),
    ALERT_LEVEL                                  ("00002a06-0000-1000-8000-00805f9b34fb","Alert Level"),
    TX_POWER_LEVEL                               ("00002a07-0000-1000-8000-00805f9b34fb","Tx Power Level"),
    DATE_TIME                                    ("00002a08-0000-1000-8000-00805f9b34fb","Date Time"),
    DAY_OF_WEEK                                  ("00002a09-0000-1000-8000-00805f9b34fb","Day of Week"),
    DAY_DATE_TIME                                ("00002a0a-0000-1000-8000-00805f9b34fb","Day Date Time"),
    EXACT_TIME_100                               ("00002a0b-0000-1000-8000-00805f9b34fb","Exact Time 100"),
    EXACT_TIME_256                               ("00002a0c-0000-1000-8000-00805f9b34fb","Exact Time 256"),
    DST_OFFSET                                   ("00002a0d-0000-1000-8000-00805f9b34fb","DST Offset"),
    TIME_ZONE                                    ("00002a0e-0000-1000-8000-00805f9b34fb","Time Zone"),
    LOCAL_TIME_INFORMATION                       ("00002a0f-0000-1000-8000-00805f9b34fb","Local Time Information"),
    SECONDARY_TIME_ZONE                          ("00002a10-0000-1000-8000-00805f9b34fb","Secondary Time Zone"),
    TIME_WITH_DST                                ("00002a11-0000-1000-8000-00805f9b34fb","Time with DST"),
    TIME_ACCURACY                                ("00002a12-0000-1000-8000-00805f9b34fb","Time Accuracy"),
    TIME_SOURCE                                  ("00002a13-0000-1000-8000-00805f9b34fb","Time Source"),
    REFERENCE_TIME_INFORMATION                   ("00002a14-0000-1000-8000-00805f9b34fb","Reference Time Information"),
    TIME_BROADCAST                               ("00002a15-0000-1000-8000-00805f9b34fb","Time Broadcast"),
    TIME_UPDATE_CONTROL_POINT                    ("00002a16-0000-1000-8000-00805f9b34fb","Time Update Control Point"),
    TIME_UPDATE_STATE                            ("00002a17-0000-1000-8000-00805f9b34fb","Time Update State"),
    GLUCOSE_MEASUREMENT                          ("00002a18-0000-1000-8000-00805f9b34fb","Glucose Measurement"),
    BATTERY_LEVEL                                ("00002a19-0000-1000-8000-00805f9b34fb","Battery Level"),
    BATTERY_POWER_STATE                          ("00002a1a-0000-1000-8000-00805f9b34fb","Battery Power State"),
    BATTERY_LEVEL_STATE                          ("00002a1b-0000-1000-8000-00805f9b34fb","Battery Level State"),
    TEMPERATURE_MEASUREMENT                      ("00002a1c-0000-1000-8000-00805f9b34fb","Temperature Measurement"),
    TEMPERATURE_TYPE                             ("00002a1d-0000-1000-8000-00805f9b34fb","Temperature Type"),
    INTERMEDIATE_TEMPERATURE                     ("00002a1e-0000-1000-8000-00805f9b34fb","Intermediate Temperature"),
    TEMPERATURE_CELSIUS                          ("00002a1f-0000-1000-8000-00805f9b34fb","Temperature Celsius"),
    TEMPERATURE_FAHRENHEIT                       ("00002a20-0000-1000-8000-00805f9b34fb","Temperature Fahrenheit"),
    MEASUREMENT_INTERVAL                         ("00002a21-0000-1000-8000-00805f9b34fb","Measurement Interval"),
    BOOT_KEYBOARD_INPUT_REPORT                   ("00002a22-0000-1000-8000-00805f9b34fb","Boot Keyboard Input Report"),
    SYSTEM_ID                                    ("00002a23-0000-1000-8000-00805f9b34fb","System ID"),
    MODEL_NUMBER_STRING                          ("00002a24-0000-1000-8000-00805f9b34fb","Model Number String"),
    SERIAL_NUMBER_STRING                         ("00002a25-0000-1000-8000-00805f9b34fb","Serial Number String"),
    FIRMWARE_REVISION_STRING                     ("00002a26-0000-1000-8000-00805f9b34fb","Firmware Revision String"),
    HARDWARE_REVISION_STRING                     ("00002a27-0000-1000-8000-00805f9b34fb","Hardware Revision String"),
    SOFTWARE_REVISION_STRING                     ("00002a28-0000-1000-8000-00805f9b34fb","Software Revision String"),
    MANUFACTURER_NAME_STRING                     ("00002a29-0000-1000-8000-00805f9b34fb","Manufacturer Name String"),
    IEEE_11073_20601_REGULATORY_CERT_DATA        ("00002a2a-0000-1000-8000-00805f9b34fb","IEEE 11073-20601 Regulatory Certification Data"),
    CURRENT_TIME                                 ("00002a2b-0000-1000-8000-00805f9b34fb","Current Time"),
    MAGNETIC_DECLINATION                         ("00002a2c-0000-1000-8000-00805f9b34fb","Magnetic Declination"),
    POSITION_2D                                  ("00002a2f-0000-1000-8000-00805f9b34fb","Position 2D"),
    POSITION_3D                                  ("00002a30-0000-1000-8000-00805f9b34fb","Position 3D"),
    SCAN_REFRESH                                 ("00002a31-0000-1000-8000-00805f9b34fb","Scan Refresh"),
    BOOT_KEYBOARD_OUTPUT_REPORT                  ("00002a32-0000-1000-8000-00805f9b34fb","Boot Keyboard Output Report"),
    BOOT_MOUSE_INPUT_REPORT                      ("00002a33-0000-1000-8000-00805f9b34fb","Boot Mouse Input Report"),
    GLUCOSE_MEASUREMENT_CONTEXT                  ("00002a34-0000-1000-8000-00805f9b34fb","Glucose Measurement Context"),
    BLOOD_PRESSURE_MEASUREMENT                   ("00002a35-0000-1000-8000-00805f9b34fb","Blood Pressure Measurement"),
    INTERMEDIATE_CUFF_PRESSURE                   ("00002a36-0000-1000-8000-00805f9b34fb","Intermediate Cuff Pressure"),
    HEART_RATE_MEASUREMENT                       ("00002a37-0000-1000-8000-00805f9b34fb","Heart Rate Measurement"),
    BODY_SENSOR_LOCATION                         ("00002a38-0000-1000-8000-00805f9b34fb","Body Sensor Location"),
    HEART_RATE_CONTROL_POINT                     ("00002a39-0000-1000-8000-00805f9b34fb","Heart Rate Control Point"),
    REMOVABLE                                    ("00002a3a-0000-1000-8000-00805f9b34fb","Removable"),
    SERVICE_REQUIRED                             ("00002a3b-0000-1000-8000-00805f9b34fb","Service Required"),
    SCIENTIFIC_TEMPERATURE_CELSIUS               ("00002a3c-0000-1000-8000-00805f9b34fb","Scientific Temperature Celsius"),
    STRING                                       ("00002a3d-0000-1000-8000-00805f9b34fb","String"),
    NETWORK_AVAILABILITY                         ("00002a3e-0000-1000-8000-00805f9b34fb","Network Availability"),
    ALERT_STATUS                                 ("00002a3f-0000-1000-8000-00805f9b34fb","Alert Status"),
    RINGER_CONTROL_POINT                         ("00002a40-0000-1000-8000-00805f9b34fb","Ringer Control point"),
    RINGER_SETTING                               ("00002a41-0000-1000-8000-00805f9b34fb","Ringer Setting"),
    ALERT_CATEGORY_ID_BIT_MASK                   ("00002a42-0000-1000-8000-00805f9b34fb","Alert Category ID Bit Mask"),
    ALERT_CATEGORY_ID                            ("00002a43-0000-1000-8000-00805f9b34fb","Alert Category ID"),
    ALERT_NOTIFICATION_CONTROL_POINT             ("00002a44-0000-1000-8000-00805f9b34fb","Alert Notification Control Point"),
    UNREAD_ALERT_STATUS                          ("00002a45-0000-1000-8000-00805f9b34fb","Unread Alert Status"),
    NEW_ALERT                                    ("00002a46-0000-1000-8000-00805f9b34fb","New Alert"),
    SUPPORTED_NEW_ALERT_CATEGORY                 ("00002a47-0000-1000-8000-00805f9b34fb","Supported New Alert Category"),
    SUPPORTED_UNREAD_ALERT_CATEGORY              ("00002a48-0000-1000-8000-00805f9b34fb","Supported Unread Alert Category"),
    BLOOD_PRESSURE_FEATURE                       ("00002a49-0000-1000-8000-00805f9b34fb","Blood Pressure Feature"),
    HID_INFORMATION                              ("00002a4a-0000-1000-8000-00805f9b34fb","HID Information"),
    REPORT_MAP                                   ("00002a4b-0000-1000-8000-00805f9b34fb","Report Map"),
    HID_CONTROL_POINT                            ("00002a4c-0000-1000-8000-00805f9b34fb","HID Control Point"),
    REPORT                                       ("00002a4d-0000-1000-8000-00805f9b34fb","Report"),
    PROTOCOL_MODE                                ("00002a4e-0000-1000-8000-00805f9b34fb","Protocol Mode"),
    SCAN_INTERVAL_WINDOW                         ("00002a4f-0000-1000-8000-00805f9b34fb","Scan Interval Window"),
    PNP_ID                                       ("00002a50-0000-1000-8000-00805f9b34fb","PnP ID"),
    GLUCOSE_FEATURE                              ("00002a51-0000-1000-8000-00805f9b34fb","Glucose Feature"),
    RECORD_ACCESS_CONTROL_POINT                  ("00002a52-0000-1000-8000-00805f9b34fb","Record Access Control Point"),
    RSC_MEASUREMENT                              ("00002a53-0000-1000-8000-00805f9b34fb","RSC Measurement"),
    RSC_FEATURE                                  ("00002a54-0000-1000-8000-00805f9b34fb","RSC Feature"),
    SC_CONTROL_POINT                             ("00002a55-0000-1000-8000-00805f9b34fb","SC Control Point"),
    DIGITAL                                      ("00002a56-0000-1000-8000-00805f9b34fb","Digital"),
    DIGITAL_OUTPUT                               ("00002a57-0000-1000-8000-00805f9b34fb","Digital Output"),
    ANALOG                                       ("00002a58-0000-1000-8000-00805f9b34fb","Analog"),
    ANALOG_OUTPUT                                ("00002a59-0000-1000-8000-00805f9b34fb","Analog Output"),
    AGGREGATE                                    ("00002a5a-0000-1000-8000-00805f9b34fb","Aggregate"),
    CSC_MEASUREMENT                              ("00002a5b-0000-1000-8000-00805f9b34fb","CSC Measurement"),
    CSC_FEATURE                                  ("00002a5c-0000-1000-8000-00805f9b34fb","CSC Feature"),
    SENSOR_LOCATION                              ("00002a5d-0000-1000-8000-00805f9b34fb","Sensor Location"),
    PLX_SPOT_CHECK_MEASUREMENT                   ("00002a5e-0000-1000-8000-00805f9b34fb","PLX Spot-Check Measurement"),
    PLX_CONTINUOUS_MEASUREMENT_CHARACTERISTIC    ("00002a5f-0000-1000-8000-00805f9b34fb","PLX Continuous Measurement Characteristic"),
    PLX_FEATURES                                 ("00002a60-0000-1000-8000-00805f9b34fb","PLX Features"),
    PULSE_OXIMETRY_CONTROL_POINT                 ("00002a62-0000-1000-8000-00805f9b34fb","Pulse Oximetry Control Point"),
    CYCLING_POWER_MEASUREMENT                    ("00002a63-0000-1000-8000-00805f9b34fb","Cycling Power Measurement"),
    CYCLING_POWER_VECTOR                         ("00002a64-0000-1000-8000-00805f9b34fb","Cycling Power Vector"),
    CYCLING_POWER_FEATURE                        ("00002a65-0000-1000-8000-00805f9b34fb","Cycling Power Feature"),
    CYCLING_POWER_CONTROL_POINT                  ("00002a66-0000-1000-8000-00805f9b34fb","Cycling Power Control Point"),
    LOCATION_AND_SPEED_CHARACTERISTIC            ("00002a67-0000-1000-8000-00805f9b34fb","Location and Speed Characteristic"),
    NAVIGATION                                   ("00002a68-0000-1000-8000-00805f9b34fb","Navigation"),
    POSITION_QUALITY                             ("00002a69-0000-1000-8000-00805f9b34fb","Position Quality"),
    LN_FEATURE                                   ("00002a6a-0000-1000-8000-00805f9b34fb","LN Feature"),
    LN_CONTROL_POINT                             ("00002a6b-0000-1000-8000-00805f9b34fb","LN Control Point"),
    ELEVATION                                    ("00002a6c-0000-1000-8000-00805f9b34fb","Elevation"),
    PRESSURE                                     ("00002a6d-0000-1000-8000-00805f9b34fb","Pressure"),
    TEMPERATURE                                  ("00002a6e-0000-1000-8000-00805f9b34fb","Temperature"),
    HUMIDITY                                     ("00002a6f-0000-1000-8000-00805f9b34fb","Humidity"),
    TRUE_WIND_SPEED                              ("00002a70-0000-1000-8000-00805f9b34fb","True Wind Speed"),
    TRUE_WIND_DIRECTION                          ("00002a71-0000-1000-8000-00805f9b34fb","True Wind Direction"),
    APPARENT_WIND_SPEED                          ("00002a72-0000-1000-8000-00805f9b34fb","Apparent Wind Speed"),
    APPARENT_WIND_DIRECTION                      ("00002a73-0000-1000-8000-00805f9b34fb","Apparent Wind Direction"),
    GUST_FACTOR                                  ("00002a74-0000-1000-8000-00805f9b34fb","Gust Factor"),
    POLLEN_CONCENTRATION                         ("00002a75-0000-1000-8000-00805f9b34fb","Pollen Concentration"),
    UV_INDEX                                     ("00002a76-0000-1000-8000-00805f9b34fb","UV Index"),
    IRRADIANCE                                   ("00002a77-0000-1000-8000-00805f9b34fb","Irradiance"),
    RAINFALL                                     ("00002a78-0000-1000-8000-00805f9b34fb","Rainfall"),
    WIND_CHILL                                   ("00002a79-0000-1000-8000-00805f9b34fb","Wind Chill"),
    HEAT_INDEX                                   ("00002a7a-0000-1000-8000-00805f9b34fb","Heat Index"),
    DEW_POINT                                    ("00002a7b-0000-1000-8000-00805f9b34fb","Dew Point"),
    DESCRIPTOR_VALUE_CHANGED                     ("00002a7d-0000-1000-8000-00805f9b34fb","Descriptor Value Changed"),
    AEROBIC_HEART_RATE_LOWER_LIMIT               ("00002a7e-0000-1000-8000-00805f9b34fb","Aerobic Heart Rate Lower Limit"),
    AEROBIC_THRESHOLD                            ("00002a7f-0000-1000-8000-00805f9b34fb","Aerobic Threshold"),
    AGE                                          ("00002a80-0000-1000-8000-00805f9b34fb","Age"),
    ANAEROBIC_HEART_RATE_LOWER_LIMIT             ("00002a81-0000-1000-8000-00805f9b34fb","Anaerobic Heart Rate Lower Limit"),
    ANAEROBIC_HEART_RATE_UPPER_LIMIT             ("00002a82-0000-1000-8000-00805f9b34fb","Anaerobic Heart Rate Upper Limit"),
    ANAEROBIC_THRESHOLD                          ("00002a83-0000-1000-8000-00805f9b34fb","Anaerobic Threshold"),
    AEROBIC_HEART_RATE_UPPER_LIMIT               ("00002a84-0000-1000-8000-00805f9b34fb","Aerobic Heart Rate Upper Limit"),
    DATE_OF_BIRTH                                ("00002a85-0000-1000-8000-00805f9b34fb","Date of Birth"),
    DATE_OF_THRESHOLD_ASSESSMENT                 ("00002a86-0000-1000-8000-00805f9b34fb","Date of Threshold Assessment"),
    EMAIL_ADDRESS                                ("00002a87-0000-1000-8000-00805f9b34fb","Email Address"),
    FAT_BURN_HEART_RATE_LOWER_LIMIT              ("00002a88-0000-1000-8000-00805f9b34fb","Fat Burn Heart Rate Lower Limit"),
    FAT_BURN_HEART_RATE_UPPER_LIMIT              ("00002a89-0000-1000-8000-00805f9b34fb","Fat Burn Heart Rate Upper Limit"),
    FIRST_NAME                                   ("00002a8a-0000-1000-8000-00805f9b34fb","First Name"),
    FIVE_ZONE_HEART_RATE_LIMITS                  ("00002a8b-0000-1000-8000-00805f9b34fb","Five Zone Heart Rate Limits"),
    GENDER                                       ("00002a8c-0000-1000-8000-00805f9b34fb","Gender"),
    HEART_RATE_MAX                               ("00002a8d-0000-1000-8000-00805f9b34fb","Heart Rate Max"),
    HEIGHT                                       ("00002a8e-0000-1000-8000-00805f9b34fb","Height"),
    HIP_CIRCUMFERENCE                            ("00002a8f-0000-1000-8000-00805f9b34fb","Hip Circumference"),
    LAST_NAME                                    ("00002a90-0000-1000-8000-00805f9b34fb","Last Name"),
    MAXIMUM_RECOMMENDED_HEART_RATE               ("00002a91-0000-1000-8000-00805f9b34fb","Maximum Recommended Heart Rate"),
    RESTING_HEART_RATE                           ("00002a92-0000-1000-8000-00805f9b34fb","Resting Heart Rate"),
    SPORT_TYPE_FOR_AEROBIC_AND_ANAEROBIC_THRESHLD("00002a93-0000-1000-8000-00805f9b34fb","Sport Type For Aerobic And Anaerobic Threshold"),
    THREE_ZONE_HEART_RATE_LIMITS                 ("00002a94-0000-1000-8000-00805f9b34fb","Three Zone Heart Rate Limits"),
    TWO_ZONE_HEART_RATE_LIMIT                    ("00002a95-0000-1000-8000-00805f9b34fb","Two Zone Heart Rate Limit"),
    VO2_MAX                                      ("00002a96-0000-1000-8000-00805f9b34fb","VO2 Max"),
    WAIST_CIRCUMFERENCE                          ("00002a97-0000-1000-8000-00805f9b34fb","Waist Circumference"),
    WEIGHT                                       ("00002a98-0000-1000-8000-00805f9b34fb","Weight"),
    DATABASE_CHANGE_INCREMENT                    ("00002a99-0000-1000-8000-00805f9b34fb","Database Change Increment"),
    USER_INDEX                                   ("00002a9a-0000-1000-8000-00805f9b34fb","User Index"),
    BODY_COMPOSITION_FEATURE                     ("00002a9b-0000-1000-8000-00805f9b34fb","Body Composition Feature"),
    BODY_COMPOSITION_MEASUREMENT                 ("00002a9c-0000-1000-8000-00805f9b34fb","Body Composition Measurement"),
    WEIGHT_MEASUREMENT                           ("00002a9d-0000-1000-8000-00805f9b34fb","Weight Measurement"),
    WEIGHT_SCALE_FEATURE                         ("00002a9e-0000-1000-8000-00805f9b34fb","Weight Scale Feature"),
    USER_CONTROL_POINT                           ("00002a9f-0000-1000-8000-00805f9b34fb","User Control Point"),
    MAGNETIC_FLUX_DENSITY_2D                     ("00002aa0-0000-1000-8000-00805f9b34fb","Magnetic Flux Density - 2D"),
    MAGNETIC_FLUX_DENSITY_3D                     ("00002aa1-0000-1000-8000-00805f9b34fb","Magnetic Flux Density - 3D"),
    LANGUAGE                                     ("00002aa2-0000-1000-8000-00805f9b34fb","Language"),
    BAROMETRIC_PRESSURE_TREND                    ("00002aa3-0000-1000-8000-00805f9b34fb","Barometric Pressure Trend"),
    BOND_MANAGEMENT_CONTROL_POINT                ("00002aa4-0000-1000-8000-00805f9b34fb","Bond Management Control Point"),
    BOND_MANAGEMENT_FEATURES                     ("00002aa5-0000-1000-8000-00805f9b34fb","Bond Management Features"),
    CENTRAL_ADDRESS_RESOLUTION                   ("00002aa6-0000-1000-8000-00805f9b34fb","Central Address Resolution"),
    CGM_MEASUREMENT                              ("00002aa7-0000-1000-8000-00805f9b34fb","CGM Measurement"),
    CGM_FEATURE                                  ("00002aa8-0000-1000-8000-00805f9b34fb","CGM Feature"),
    CGM_STATUS                                   ("00002aa9-0000-1000-8000-00805f9b34fb","CGM Status"),
    CGM_SESSION_START_TIME                       ("00002aaa-0000-1000-8000-00805f9b34fb","CGM Session Start Time"),
    CGM_SESSION_RUN_TIME                         ("00002aab-0000-1000-8000-00805f9b34fb","CGM Session Run Time"),
    CGM_SPECIFIC_OPS_CONTROL_POINT               ("00002aac-0000-1000-8000-00805f9b34fb","CGM Specific Ops Control Point"),
    INDOOR_POSITIONING_CONFIGURATION             ("00002aad-0000-1000-8000-00805f9b34fb","Indoor Positioning Configuration"),
    LATITUDE                                     ("00002aae-0000-1000-8000-00805f9b34fb","Latitude"),
    LONGITUDE                                    ("00002aaf-0000-1000-8000-00805f9b34fb","Longitude"),
    LOCAL_NORTH_COORDINATE                       ("00002ab0-0000-1000-8000-00805f9b34fb","Local North Coordinate"),
    LOCAL_EAST_COORDINATE                        ("00002ab1-0000-1000-8000-00805f9b34fb","Local East Coordinate"),
    FLOOR_NUMBER                                 ("00002ab2-0000-1000-8000-00805f9b34fb","Floor Number"),
    ALTITUDE                                     ("00002ab3-0000-1000-8000-00805f9b34fb","Altitude"),
    UNCERTAINTY                                  ("00002ab4-0000-1000-8000-00805f9b34fb","Uncertainty"),
    LOCATION_NAME                                ("00002ab5-0000-1000-8000-00805f9b34fb","Location Name"),
    URI                                          ("00002ab6-0000-1000-8000-00805f9b34fb","URI"),
    HTTP_HEADERS                                 ("00002ab7-0000-1000-8000-00805f9b34fb","HTTP Headers"),
    HTTP_STATUS_CODE                             ("00002ab8-0000-1000-8000-00805f9b34fb","HTTP Status Code"),
    HTTP_ENTITY_BODY                             ("00002ab9-0000-1000-8000-00805f9b34fb","HTTP Entity Body"),
    HTTP_CONTROL_POINT                           ("00002aba-0000-1000-8000-00805f9b34fb","HTTP Control Point"),
    HTTPS_SECURITY                               ("00002abb-0000-1000-8000-00805f9b34fb","HTTPS Security"),
    TDS_CONTROL_POINT                            ("00002abc-0000-1000-8000-00805f9b34fb","TDS Control Point"),
    OTS_FEATURE                                  ("00002abd-0000-1000-8000-00805f9b34fb","OTS Feature"),
    OBJECT_NAME                                  ("00002abe-0000-1000-8000-00805f9b34fb","Object Name"),
    OBJECT_TYPE                                  ("00002abf-0000-1000-8000-00805f9b34fb","Object Type"),
    OBJECT_SIZE                                  ("00002ac0-0000-1000-8000-00805f9b34fb","Object Size"),
    OBJECT_FIRST_CREATED                         ("00002ac1-0000-1000-8000-00805f9b34fb","Object First-Created"),
    OBJECT_LAST_MODIFIED                         ("00002ac2-0000-1000-8000-00805f9b34fb","Object Last-Modified"),
    OBJECT_ID                                    ("00002ac3-0000-1000-8000-00805f9b34fb","Object ID"),
    OBJECT_PROPERTIES                            ("00002ac4-0000-1000-8000-00805f9b34fb","Object Properties"),
    OBJECT_ACTION_CONTROL_POINT                  ("00002ac5-0000-1000-8000-00805f9b34fb","Object Action Control Point"),
    OBJECT_LIST_CONTROL_POINT                    ("00002ac6-0000-1000-8000-00805f9b34fb","Object List Control Point"),
    OBJECT_LIST_FILTER                           ("00002ac7-0000-1000-8000-00805f9b34fb","Object List Filter"),
    OBJECT_CHANGED                               ("00002ac8-0000-1000-8000-00805f9b34fb","Object Changed"),
    RESOLVABLE_PRIVATE_ADDRESS_ONLY              ("00002ac9-0000-1000-8000-00805f9b34fb","Resolvable Private Address Only"),
    DATE_UTC                                     ("00002aed-0000-1000-8000-00805f9b34fb","Date UTC"),
    RC_FEATURE                                   ("00002b1d-0000-1000-8000-00805f9b34fb","RC Feature"),
    RC_SETTINGS                                  ("00002b1e-0000-1000-8000-00805f9b34fb","RC Settings"),
    RECONNECTION_CONFIGURATION_CONTROL_POINT     ("00002b1f-0000-1000-8000-00805f9b34fb","Reconnection Configuration Control Point"),
    FTMS_FITNESS_MACHINE_FEATURE                 ("00002acc-0000-1000-8000-00805f9b34fb","Fitness Machine Feature"),
    FTMS_TREADMILL_DATA                          ("00002acd-0000-1000-8000-00805f9b34fb","Treadmill Data"),
    FTMS_CROSS_TRAINER_DATA                      ("00002ace-0000-1000-8000-00805f9b34fb","Cross Trainer Data"),
    FTMS_STEP_CLIMBER_DATA                       ("00002acf-0000-1000-8000-00805f9b34fb","Step Climber Data"),
    FTMS_STAIR_CLIMBER_DATA                      ("00002ad0-0000-1000-8000-00805f9b34fb","Stair Climber Data"),
    FTMS_ROWER_DATA                              ("00002ad1-0000-1000-8000-00805f9b34fb","Rower Data"),
    FTMS_INDOOR_BIKE_DATA                        ("00002ad2-0000-1000-8000-00805f9b34fb","Indoor Bike Data"),
    FTMS_TRAINING_STATUS                         ("00002ad3-0000-1000-8000-00805f9b34fb","Training Status"),
    FTMS_SUPPORTED_SPEED_RANGE                   ("00002ad4-0000-1000-8000-00805f9b34fb","Supported Speed Range"),
    FTMS_SUPPORTED_INCLINATION_RANGE             ("00002ad5-0000-1000-8000-00805f9b34fb","Supported Inclination Range"),
    FTMS_SUPPORTED_RESISTANCE_LEVEL_RANGE        ("00002ad6-0000-1000-8000-00805f9b34fb","Supported Resistance Level Range"),
    FTMS_SUPPORTED_HEART_RATE_RANGE              ("00002ad7-0000-1000-8000-00805f9b34fb","Supported Heart Rate Range"),
    FTMS_SUPPORTED_POWER_RANGE                   ("00002ad8-0000-1000-8000-00805f9b34fb","Supported Power Range"),
    FTMS_FITNESS_MACHINE_CONTROL_POINT           ("00002ad9-0000-1000-8000-00805f9b34fb","Fitness Machine Control Point"),
    FTMS_FITNESS_MACHINE_STATUS                  ("00002ada-0000-1000-8000-00805f9b34fb","Fitness Machine Status"),
    FTMS_HUAWAI_FTMS_EXTENSION                   ("d18d2c10-c44c-11e8-a355-529269fb1459","Huawai FTMS extension");

    override fun toString(): String {
        return displayName
    }

    fun getUUIDStr(): String { return uuid }

    fun getUUID(): UUID { return UUID.fromString(uuid) }

    companion object {
        fun fromUUIDString(uuidString: String): BleCharacteristic? {
            return BleCharacteristic.values().find { it.uuid.equals(uuidString, ignoreCase = true) }
        }

        fun fromName(name: String?): BleCharacteristic? {
            return BleCharacteristic.values().find { it.name.equals(name, ignoreCase = true) }
        }

        fun fromDisplayName(displayName: String?): BleCharacteristic? {
            return BleCharacteristic.values().find { it.displayName.equals(displayName, ignoreCase = true) }
        }

        fun getSafeName(uuidString: String): String {
            val bleCharacteristic = BleCharacteristic.fromUUIDString(uuidString.lowercase())
            val charName = bleCharacteristic?.toString() ?: "Unknown Characteristic '${uuidString}'"
            return charName
        }

        fun getSafeName(uuid: UUID): String {
            return getSafeName(uuid.toString())
        }
    }
}