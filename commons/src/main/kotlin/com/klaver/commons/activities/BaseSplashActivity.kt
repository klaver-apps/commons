package com.klaver.commons.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.klaver.commons.extensions.syncGlobalConfig

abstract class BaseSplashActivity : AppCompatActivity() {
    abstract fun initActivity()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // The launch screen (Android SplashScreen API, SplashTheme) shows the icon on bg;
        // the colors come from the design tokens, nothing to copy into the preferences.
        syncGlobalConfig {
            initActivity()
        }
    }
}
