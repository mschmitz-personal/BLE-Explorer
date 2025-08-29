package com.example.blelibrary.parser

import com.example.blelibrary.BleParser
import kotlin.collections.set

//
// Default parser, which just returns the raw data as is
//
class DefaultParser: BleParser() {
    override fun getParserName(): String {
        return "Default Parser"
    }

    override fun parse(data: ByteArray) {
        super.parse(data)

        dataParsed.clear()
        dataParsed["Raw"] = getRawDataStr()
    }

    override fun getParsedDataStr(): String {
        return dataRaw.joinToString(separator = " ", prefix = "[", postfix = "]")
    }
}