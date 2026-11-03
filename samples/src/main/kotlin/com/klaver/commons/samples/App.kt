package com.klaver.commons.samples

import com.github.ajalt.reprint.core.Reprint
import com.klaver.commons.KlaverApp

class App : KlaverApp() {
    override fun onCreate() {
        super.onCreate()
        Reprint.initialize(this)
    }
}
