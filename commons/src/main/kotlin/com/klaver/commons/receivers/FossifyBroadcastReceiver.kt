package com.klaver.commons.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.klaver.commons.extensions.syncGlobalConfig
import com.klaver.commons.helpers.MyContentProvider

class FossifyBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == MyContentProvider.ACTION_GLOBAL_CONFIG_UPDATED) {
            context?.let {
                val pendingResult = goAsync()
                it.syncGlobalConfig { pendingResult.finish() }
            }
        }
    }
}
