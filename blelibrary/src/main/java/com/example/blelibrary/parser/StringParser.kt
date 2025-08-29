package com.example.blelibrary.parser

import com.example.blelibrary.BleParser

//
// parser of a characteristics, which just returns a single string
//
class StringParser: BleParser() {
    override fun getParserName(): String {
        return "String Parser"
    }

    override fun parse(data: ByteArray) {
        super.parse(data)

        dataParsed.clear()
        dataParsed["String"] = String(data, Charsets.UTF_8)
    }

    override fun getParsedDataStr(): String {
        return dataParsed["String"].toString()
    }
}