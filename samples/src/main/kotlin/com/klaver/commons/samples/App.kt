package com.klaver.commons.samples

import com.github.ajalt.reprint.core.Reprint
import com.klaver.commons.FossifyApp

class App : FossifyApp() {
    override fun onCreate() {
        super.onCreate()
        Reprint.initialize(this)
    }
}
