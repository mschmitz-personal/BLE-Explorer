package com.example.bleexplorer

import android.content.Context
import android.content.SharedPreferences
import com.example.blelibrary.BleService


class AppPreferences(context: Context) {

    companion object {
        const val PREFS_NAME                = "com.example.bleexplorer.prefs"
        const val KEY_FILTER_UNKNOWN        = "filter_unknown"
        const val KEY_FILTER_SERVICE        = "filter_service"
    }

    private val sharedPref: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = sharedPref.edit()

    // --- Selected Device Address ---
    var filterUnknown: Boolean
        get() = sharedPref.getBoolean(KEY_FILTER_UNKNOWN, false)
        set(value) {
            editor.putBoolean(KEY_FILTER_UNKNOWN, value).apply()
        }

    // --- Selected Device Name ---
    var filterService: BleService
        get() {
            val serviceName = sharedPref.getString(KEY_FILTER_SERVICE, BleService.ANY_SERVICE.name)
            return BleService.fromName(serviceName) ?: BleService.ANY_SERVICE
        }
        set(value) {
            editor.putString(KEY_FILTER_SERVICE, value.name)
            editor.apply()
        }


    fun clearAll() {
        editor.clear().apply()
    }

}