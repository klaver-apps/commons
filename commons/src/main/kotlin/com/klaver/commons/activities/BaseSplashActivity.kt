package com.klaver.commons.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.klaver.commons.extensions.syncGlobalConfig

abstract class BaseSplashActivity : AppCompatActivity() {
    abstract fun initActivity()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ardoise : l'écran de lancement (API SplashScreen d'Android, SplashTheme) montre l'icône sur bg ;
        // les couleurs viennent des jetons, rien à recopier dans les préférences.
        syncGlobalConfig {
            initActivity()
        }
    }
}
