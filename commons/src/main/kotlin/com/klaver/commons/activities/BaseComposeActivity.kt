package com.klaver.commons.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.klaver.commons.extensions.baseConfig
import com.klaver.commons.helpers.REQUEST_APP_UNLOCK

abstract class BaseComposeActivity : ComponentActivity() {
    private var useBinaryStorageUnits = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        useBinaryStorageUnits = baseConfig.useBinaryStorageUnits
    }

    override fun onResume() {
        super.onResume()
        if (useBinaryStorageUnits != baseConfig.useBinaryStorageUnits) {
            recreate()
            return
        }
        maybeLaunchAppUnlockActivity(REQUEST_APP_UNLOCK)
    }
}
