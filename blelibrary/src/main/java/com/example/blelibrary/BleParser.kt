package com.example.blelibrary

import android.util.Log
import com.example.blelibrary.BleDeviceManager.Companion.TAG
import com.example.blelibrary.parser.DefaultParser
import com.example.blelibrary.parser.FitnessMachineStatusParser
import com.example.blelibrary.parser.IndoorBikeDataParser
import com.example.blelibrary.parser.StrParser
import java.nio.ByteBuffer
import kotlin.collections.iterator
import kotlin.collections.joinToString

// "abstract" base class for all parser
// take raw data, parses it and return parsed data and a description of it
open class BleParser() {
    protected lateinit var dataRaw: ByteArray
    protected var dataParsed: MutableMap<String, Any> = mutableMapOf()

    // data classs used for describing a specific value returned from a Parser.
    // For an example see the "IndoorBikeParser"
    //  name = "Instantious Speed"
    //  type = ParsedDataType.FLOAT
    //  unit = "km/h"
    //  description = "Speed in km/h"
    data class ParsedDataDescriptor(
        val name: String,
        val title: String,
        val type: ParsedDataType,
        val unit: String,
        val description: String,
        val min: Any? = null,
        val max: Any? = null
    )

    // enum for all supported data types potentially returned by a parser
    enum class ParsedDataType(val key: String) {
        STRING("String"),
        INT("Integer"),
        FLOAT("Float");

        companion object {
            fun fromKey(key: String?): ParsedDataType =
                values().find { it.key == key } ?: STRING // Default to SPEED
        }
    }

    open fun parse(data: ByteArray) {
        dataRaw = data
    }

    open fun getParsedDataStr(): String {
        val sb: StringBuilder = StringBuilder()
        // iterate over dataParsed by key
        for ((key, value) in dataParsed) {
            sb.append("$key: $value, ")
        }
        return sb.toString()
    }

    open fun getParserName(): String {
        return "Parser Base Class"
    }

    // this is an optional overload, so an empty map means, no description
    open fun getDataDescription(): Map<String, ParsedDataDescriptor> {
        return mapOf<String, ParsedDataDescriptor>()
    }

    //
    // standard functions (no point overiding)
    fun getRawData(): ByteArray {
        return dataRaw
    }

    fun getRawDataStr(): String {
        // return something like: "[10, 20, 30, ...]"
        return dataRaw.joinToString(separator = " ", prefix = "[", postfix = "]")
    }

    fun getParsedData(): MutableMap<String, Any> {
        return dataParsed
    }

    //
    // some utility functions (handy for implementing parsers)
    //
    public fun isBitSet(flags: Int, bitPosition: Int): Boolean {
        return (flags shr bitPosition) and 1 == 1
    }

    public fun readUint24(buffer: ByteBuffer): Int {
        val byte1 = buffer.get().toInt() and 0xFF
        val byte2 = buffer.get().toInt() and 0xFF
        val byte3 = buffer.get().toInt() and 0xFF
        return byte1 or (byte2 shl 8) or (byte3 shl 16)
    }
}

object BleParserRegistry {
    private val parsers = mutableMapOf<String, BleParser>()

    fun registerParser(uuidString: String, parser: BleParser) {
        Log.d(TAG, "registerParser(): registering for UUID: $uuidString parser ${parser.getParserName()}")
        parsers[uuidString] = parser
    }

    fun getParserForUUID(uuid: String): BleParser {
        // if we do not have any known parsers, then register them
        if(parsers.isEmpty())
            registerKnownParsers()

        return if (parsers.containsKey(uuid))
            parsers[uuid]!!
        else
            DefaultParser()
    }

    // register all known parsers
    fun registerKnownParsers() {
        Log.d(TAG, "registerKnownParsers(): called")

        //
        // Generic characteristics
        //
        registerParser("00002a29-0000-1000-8000-00805f9b34fb", StrParser())  // MANUFACTURER_NAME_STRING_UUID
        registerParser("00002a24-0000-1000-8000-00805f9b34fb", StrParser())  // MODEL_NUMBER_STRING_UUID
        registerParser("00002a25-0000-1000-8000-00805f9b34fb", StrParser())  // SERIAL_NUMBER_STRING_UUID
        registerParser("00002a25-0000-1000-8000-00805f9b34fb", StrParser())  // FIRMWARE_REVISION_STRING_UUID
        registerParser("00002a27-0000-1000-8000-00805f9b34fb", StrParser())  // HARDWARE_REVISION_STRING_UUID
        registerParser("00002a28-0000-1000-8000-00805f9b34fb", StrParser())  // SOFTWARE_REVISION_STRING_UUID
        registerParser("00002a00-0000-1000-8000-00805f9b34fb", StrParser())  // DEVICE_NAME_STRING_UUID

        //
        // FTMS characteristics
        //
        registerParser("00002ad2-0000-1000-8000-00805f9b34fb", IndoorBikeDataParser())
        registerParser("00002ada-0000-1000-8000-00805f9b34fb", FitnessMachineStatusParser())

        Log.d(TAG, "registerKnownParsers(): finished")
    }
}

fun ByteArray.toHexString(): String = joinToString(separator = " ", prefix = "[", postfix = "]") { String.format("%02X", it) }
