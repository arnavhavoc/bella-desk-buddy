package com.arnavhavoc.bella.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.arnavhavoc.bella.data.BellaPreferences
import com.arnavhavoc.bella.ui.MainActivity

class BellaBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != QUICKBOOT_POWERON) return
        val enabled = context
            .getSharedPreferences(BellaPreferences.BOOT_PREFS, Context.MODE_PRIVATE)
            .getBoolean(BellaPreferences.KEY_BOOT_ENABLED, false)
        if (!enabled) return
        try {
            context.startActivity(
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Auto-start on boot failed (check MIUI Autostart & Display pop-up permissions)", e)
        }
    }

    companion object {
        private const val TAG = "BellaBootReceiver"
        private const val QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    }
}
