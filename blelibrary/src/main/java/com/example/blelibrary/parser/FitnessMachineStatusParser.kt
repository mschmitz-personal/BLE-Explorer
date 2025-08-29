package com.example.blelibrary.parser

import android.util.Log
import com.example.blelibrary.BleParser
import java.nio.ByteBuffer
import java.nio.ByteOrder

class FitnessMachineStatusParser : BleParser() {
    private val TAG = "FitnessMachineStatusParser"

    override fun getParserName(): String {
        return "Fitness Machine Status Parser"
    }

    override fun parse(data: ByteArray) {
        super.parse(data) // Clears previous dataParsed and stores raw data

        if (data.isEmpty()) {
            Log.e(TAG, "Data is empty for Fitness Machine Status.")
            dataParsed["error"] = "Empty data received"
            return
        }

        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        val opCode = buffer.get().toInt() and 0xFF

        val pair: Pair<String, Float> = when (opCode) {
            0x00 -> Pair("Reserved for Future Use",                         -99999f)
            0x01 -> Pair("Reset",                                           -99999f)
            0x02 -> Pair("Fitness Machine Stopped or Paused by the User",   -99999f)
            0x03 -> Pair("Fitness Machine Stopped by Safety Key",           -99999f)
            0x04 -> Pair("Fitness Machine Started or Resumed by the User",  -99999f)
            0x05 -> Pair("Target Speed Changed",                            (buffer.getShort().toInt() and 0xFFFF) * 0.01f)
            0x06 -> Pair("Target Incline Changed",                          (buffer.getShort().toInt() and 0xFFFF) * 0.1f)
            0x07 -> Pair("Target Resistance Level Changed",                 (buffer.get().toInt() and 0xFF) * 1.0f)
            else -> Pair("Unknown opCode",                                  -99999f)
        }

        dataParsed["opCode"] = opCode
        dataParsed["description"] =pair.first
        if(pair.second != -99999f)
            dataParsed["value"] = pair.second
    }
}