package com.arnavhavoc.bella.service

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class ThermalSnapshot(
    val batteryCelsius: Float,
    val charging: Boolean,
    val isWarm: Boolean,
    val isHot: Boolean
)

interface ThermalSource {
    fun sample(): ThermalSnapshot
}

@Singleton
class ThermalMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) : ThermalSource {
    override fun sample(): ThermalSnapshot {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val celsius = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.getSystemService(PowerManager::class.java)?.currentThermalStatus ?: 0
        } else {
            0
        }

        val isHot = thermal >= PowerManager.THERMAL_STATUS_SEVERE || celsius >= 46f
        val isWarm = isHot || thermal >= PowerManager.THERMAL_STATUS_MODERATE || celsius >= 42f
        return ThermalSnapshot(
            batteryCelsius = celsius,
            charging = charging,
            isWarm = isWarm,
            isHot = isHot
        )
    }
}
