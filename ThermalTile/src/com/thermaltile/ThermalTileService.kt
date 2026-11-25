package com.custom.thermaltile

import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log

class ThermalTileService : TileService() {

    companion object {
        private const val TAG = "ThermalTile"
        private const val VENDOR_PROP = "vendor.thermal.profile"
        private const val VAL_COOL = "cool"
        private const val VAL_PERF = "perf"

        private val sysPropsClass by lazy {
            Class.forName("android.os.SystemProperties")
        }
        private val getMethod by lazy {
            sysPropsClass.getMethod("get", String::class.java, String::class.java)
        }
        private val setMethod by lazy {
            sysPropsClass.getMethod("set", String::class.java, String::class.java)
        }

        private fun getProp(key: String, def: String): String {
            return try {
                getMethod.invoke(null, key, def) as String
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read $key", e)
                def
            }
        }

        private fun setProp(key: String, value: String) {
            try {
                Log.i(TAG, "Setting $key -> $value")
                setMethod.invoke(null, key, value)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to set $key -> $value", e)
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        Log.d(TAG, "onStartListening()")
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val current = getProp(VENDOR_PROP, VAL_COOL)
        val next = if (current == VAL_PERF) VAL_COOL else VAL_PERF
        Log.i(TAG, "Tile clicked: current=$current, switching to next=$next")
        setProp(VENDOR_PROP, next)
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: run {
            Log.w(TAG, "qsTile is null in updateTile()")
            return
        }
        val current = getProp(VENDOR_PROP, VAL_COOL)
        val isPerf = current == VAL_PERF
        Log.i(TAG, "Updating tile UI: prop=$current, isPerf=$isPerf")

        if (isPerf) {
            tile.state = Tile.STATE_ACTIVE
            tile.label = "High Perf"
            tile.subtitle = "Performance Thermal Config"
            tile.icon = Icon.createWithResource(this, R.drawable.ic_thermal_perf)
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.label = "Cool Mode"
            tile.subtitle = "Low Temp Thermal Config"
            tile.icon = Icon.createWithResource(this, R.drawable.ic_thermal_cool)
        }
        tile.updateTile()
    }
}
