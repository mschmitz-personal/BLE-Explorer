package com.example.blelibrary.parser

import android.util.Log
import com.example.blelibrary.BleParser
import java.nio.ByteBuffer
import java.nio.ByteOrder

class IndoorBikeDataParser: BleParser()  {
    private val TAG = "IndoorBikeDataParser"
    
    private val FLAG_INST_SPEED_NOT_PRESENT = 0 // If bit 0 is 1, speed is NOT present
    private val FLAG_AVG_SPEED_PRESENT = 1
    private val FLAG_INST_CADENCE_PRESENT = 2
    private val FLAG_AVG_CADENCE_PRESENT = 3
    private val FLAG_TOTAL_DISTANCE_PRESENT = 4
    private val FLAG_RESISTANCE_LEVEL_PRESENT = 5
    private val FLAG_INST_POWER_PRESENT = 6
    private val FLAG_AVG_POWER_PRESENT = 7
    private val FLAG_EXPENDED_ENERGY_PRESENT = 8
    private val FLAG_HEART_RATE_PRESENT = 9
    private val FLAG_METABOLIC_EQUIVALENT_PRESENT = 10
    private val FLAG_ELAPSED_TIME_PRESENT = 11
    private val FLAG_REMAINING_TIME_PRESENT = 12

    override fun getParserName(): String {
        return "IndoorBikeData Parser"
    }

    override fun getDataDescription(): Map<String, ParsedDataDescriptor> {
        return mapOf(
            "instantaneousSpeed"    to ParsedDataDescriptor(
                                        "Speed",
                                        "Current Speed",
                                        ParsedDataType.FLOAT,
                                        "km/h",
                                        "Current speed in km/h",
                                        0.0F,
                                        50.0F),   // TODO: take upper limit from FTMS
            "instantaneousCadence"  to ParsedDataDescriptor(
                                        "Cadence",
                                        "Current Cadence",
                                        ParsedDataType.FLOAT,
                                        "rpm",
                                        "Current cadence in revolutions per minute",
                                        0.0F,
                                        100.0F),   // TODO: take upper limit from FTMS
            "instantaneousPower"    to ParsedDataDescriptor(
                                        "Power",
                                        "Current Power",
                                        ParsedDataType.INT,
                                        "W",
                                        "Current power output in watts",
                                        0.0F,
                                        70.0F),   // TODO: take upper limit from FTMS
            "resistanceLevel"       to ParsedDataDescriptor(
                                        "Resistance",
                                        "Resistance Level",
                                        ParsedDataType.FLOAT,
                                        "%",
                                        "Current resistance level"),
            "energyPerHour"         to ParsedDataDescriptor(
                                        "Energy/hr",
                                        "Energy Per Hour",
                                        ParsedDataType.INT,
                                        "kcal/h",
                                        "Expended energy per hour in kilocalories"),
            "energyPerMinute"       to ParsedDataDescriptor(
                                        "Energy/min",
                                        "Energy Per Minute",
                                        ParsedDataType.INT,
                                        "kcal/min",
                                        "Expended energy per minute in kilocalories"),
            "heartRate"             to ParsedDataDescriptor(
                                        "Heart Rate",
                                        "Heart Rate",
                                        ParsedDataType.INT,
                                        "BPM",
                                        "Current heart rate in beats per minute"),
            "metabolicEquivalent"   to ParsedDataDescriptor(
                                        "MET",
                                        "Metabolic Equivalent",
                                        ParsedDataType.FLOAT,
                                        "meta",
                                        "Metabolic Equivalent of Task"),
            "averageSpeed"          to ParsedDataDescriptor(
                                        "Avg Speed",
                                        "Average Speed",
                                        ParsedDataType.FLOAT,
                                        "km/h",
                                        "Average speed in km/h"),
            "averageCadence"        to ParsedDataDescriptor(
                                        "Avg Cadence",
                                        "Average Cadence",
                                        ParsedDataType.FLOAT,
                                        "rpm",
                                        "Average cadence in revolutions per minute"),
            "averagePower"          to ParsedDataDescriptor(
                                        "Avg Power",
                                        "Average Power",
                                        ParsedDataType.INT,
                                        "W",
                                        "Average power output in watts"),
            "elapsedTimeSeconds"    to ParsedDataDescriptor(
                                        "Elapsed Time",
                                        "Elapsed Time",
                                        ParsedDataType.INT,
                                        "s",
                                        "Elapsed exercise time in seconds"),
            "remainingTimeSeconds"  to ParsedDataDescriptor(
                                        "Remaining Time",
                                        "Remaining Time",
                                        ParsedDataType.INT,
                                        "s",
                                        "Remaining exercise time in seconds"),
            "totalDistance"         to ParsedDataDescriptor(
                                        "Distance",
                                        "Total Distance",
                                        ParsedDataType.INT,
                                        "m",  // Corrected from km to m
                                        "Total distance covered in meters"),
            "totalEnergy"           to ParsedDataDescriptor(
                                        "Energy",
                                        "Total Energy",
                                        ParsedDataType.INT,
                                        "kcal",
                                        "Total expended energy in kilocalories"),
        )
    }

    override fun parse(data: ByteArray) {
        super.parse(data)

        if (data.size < 2) {
            Log.e(TAG, "Data too short for flags: ${data.size} bytes")
            dataParsed["error"] = "Empty data received"
            return
        }

        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val flags = buffer.getShort().toInt() and 0xFFFF // Read 2 bytes as Uint16 for flags

        val flagsBinaryString = Integer.toBinaryString(flags).padStart(16, '0')
        Log.d(TAG, "Flags = $flags = $flagsBinaryString");


        var instSpeed: Float? = null
        var avgSpeed: Float? = null
        var instCadence: Float? = null
        var avgCadence: Float? = null
        var totalDistance: Int? = null
        var resistance: Int? = null
        var instPower: Int? = null
        var avgPower: Int? = null
        var totalEnergy: Int? = null
        var energyPerHour: Int? = null
        var energyPerMinute: Int? = null
        var heartRate: Int? = null
        var mets: Float? = null
        var elapsedTime: Int? = null
        var remainingTime: Int? = null

        // Field 0: Instantaneous Speed (Uint16, 0.01 km/h resolution)
        // This is present if FLAG_INST_SPEED_NOT_PRESENT (bit 0) is NOT set (i.e., is 0)
        if (!isBitSet(flags, FLAG_INST_SPEED_NOT_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing instSpeed");
                instSpeed = (buffer.getShort().toInt() and 0xFFFF) * 0.01f
            } else { 
                Log.w(TAG, "Buffer underflow for Inst Speed"); 
                return  
            }
        }

        // Field 1: Average Speed (Uint16, 0.01 km/h resolution)
        if (isBitSet(flags, FLAG_AVG_SPEED_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing avgSpeed");
                avgSpeed = (buffer.getShort().toInt() and 0xFFFF) * 0.01f
            } else { 
                Log.w(TAG, "Buffer underflow for Avg Speed");  
                return 
            }
        }

        // Field 2: Instantaneous Cadence (Uint16, 0.5 rpm resolution)
        if (isBitSet(flags, FLAG_INST_CADENCE_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing instCadence");
                instCadence = (buffer.getShort().toInt() and 0xFFFF) * 0.5f
            } else { 
                Log.w(TAG, "Buffer underflow for Inst Cadence"); 
                return
            }
        }

        // Field 3: Average Cadence (Uint16, 0.5 rpm resolution)
        if (isBitSet(flags, FLAG_AVG_CADENCE_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing avgCadence");
                avgCadence = (buffer.getShort().toInt() and 0xFFFF) * 0.5f
            } else { 
                Log.w(TAG, "Buffer underflow for Avg Cadence"); 
                return  
            }
        }

        // Field 4: Total Distance (Uint24, 1 meter resolution)
        if (isBitSet(flags, FLAG_TOTAL_DISTANCE_PRESENT)) {
            if (buffer.remaining() >= 3) {
                Log.d(TAG, "Parsing totalDistance");
                totalDistance = readUint24(buffer)
            } else { 
                Log.w(TAG, "Buffer underflow for Total Distance"); 
                return 
            }
        }

        // Field 5: Resistance Level (Sint16, unitless resolution - sometimes 0.1, check your device/spec)
        if (isBitSet(flags, FLAG_RESISTANCE_LEVEL_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing resistance");
                resistance = buffer.getShort().toInt()
            } else { 
                Log.w(TAG, "Buffer underflow for Resistance"); 
                return 
            }
        }

        // Field 6: Instantaneous Power (Sint16, 1 watt resolution)
        if (isBitSet(flags, FLAG_INST_POWER_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing instPower");
                instPower = buffer.getShort().toInt()
            } else { 
                Log.w(TAG, "Buffer underflow for Inst Power"); 
                return 
            }
        }

        // Field 7: Average Power (Sint16, 1 watt resolution)
        if (isBitSet(flags, FLAG_AVG_POWER_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing avgPower");
                avgPower = buffer.getShort().toInt()
            } else { 
                Log.w(TAG, "Buffer underflow for Avg Power"); 
                return 
            }
        }

        // Field 8: Expended Energy (Group: Total Uint16, PerHour Uint16, PerMinute Uint8)
        if (isBitSet(flags, FLAG_EXPENDED_ENERGY_PRESENT)) {
            if (buffer.remaining() >= 2) { // Total Energy
                Log.d(TAG, "Parsing totalEnergy");
                val temp = (buffer.getShort().toInt() and 0xFFFF)
                if(temp != 0xFFFF)
                    totalEnergy = temp
                else
                    Log.d(TAG, "Total Energy is marked as not available (0xFFFF");
            } else { 
                Log.w(TAG, "Buffer underflow for Total Energy"); 
                return
            }
            if (buffer.remaining() >= 2) { // Energy Per Hour
                Log.d(TAG, "Parsing energyPerHour");
                val temp = (buffer.getShort().toInt() and 0xFFFF)
                if(temp != 0xFFFF)
                    energyPerHour = temp
                else
                    Log.d(TAG, "Energy per hour is marked as not available (0xFFFF");
            } else { 
                Log.w(TAG, "Buffer underflow for Energy Per Hour"); 
                return
            }
            if (buffer.remaining() >= 1) { // Energy Per Minute
                Log.d(TAG, "Parsing energyPerMinute");
                val temp = (buffer.get().toInt() and 0xFF)
                if(temp != 0xFF)
                    energyPerMinute = temp
                else
                    Log.d(TAG, "Energy per minute is marked as not available (0xFF");
            } else { 
                Log.w(TAG, "Buffer underflow for Energy Per Minute"); 
                return 
            }
        }

        // Field 9: Heart Rate (Uint8, 1 bpm resolution)
        if (isBitSet(flags, FLAG_HEART_RATE_PRESENT)) {
            if (buffer.remaining() >= 1) {
                Log.d(TAG, "Parsing heartRate");
                heartRate = (buffer.get().toInt() and 0xFF)
            } else { 
                Log.w(TAG, "Buffer underflow for Heart Rate"); 
                return 
            }
        }

        // Field 10: Metabolic Equivalent (Uint8, 0.1 METs resolution)
        if (isBitSet(flags, FLAG_METABOLIC_EQUIVALENT_PRESENT)) {
            if (buffer.remaining() >= 1) {
                Log.d(TAG, "Parsing mets");
                mets = (buffer.get().toInt() and 0xFF) * 0.1f
            } else { 
                Log.w(TAG, "Buffer underflow for METs"); 
                return 
            }
        }

        // Field 11: Elapsed Time (Uint16, 1 second resolution)
        if (isBitSet(flags, FLAG_ELAPSED_TIME_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing elapsedTime");
                elapsedTime = (buffer.getShort().toInt() and 0xFFFF)
            } else { 
                Log.w(TAG, "Buffer underflow for Elapsed Time"); 
                return 
            }
        }

        // Field 12: Remaining Time (Uint16, 1 second resolution)
        if (isBitSet(flags, FLAG_REMAINING_TIME_PRESENT)) {
            if (buffer.remaining() >= 2) {
                Log.d(TAG, "Parsing remainingTime");
                remainingTime = (buffer.getShort().toInt() and 0xFFFF)
            } else { 
                Log.w(TAG, "Buffer underflow for Remaining Time"); 
                return
            }
        }

        // put the result into the map
        instSpeed?.also       { dataParsed["instantaneousSpeed"] = it }
        instCadence?.also     { dataParsed["instantaneousCadence"] = it }
        instPower?.also       { dataParsed["instantaneousPower"] = it }
        resistance?.also      { dataParsed["resistanceLevel"] = it }
        energyPerHour?.also   { dataParsed["energyPerHour"] = it }
        energyPerMinute?.also { dataParsed["energyPerMinute"] = it }
        heartRate?.also       { dataParsed["heartRate"] = it }
        mets?.also            { dataParsed["metabolicEquivalent"] = it }
        avgSpeed?.also        { dataParsed["averageSpeed"] = it }
        avgCadence?.also      { dataParsed["averageCadence"] = it }
        avgPower?.also        { dataParsed["averagePower"] = it }
        totalDistance?.also   { dataParsed["totalDistance"] = it }
        totalEnergy?.also     { dataParsed["totalEnergy"] = it }
        elapsedTime?.also     { dataParsed["elapsedTimeSeconds"] = it }
        remainingTime?.also   { dataParsed["remainingTimeSeconds"] = it }
    }
}
