package com.klaver.commons.extensions

import android.app.Application

/** The language is set in the system settings (per-app language); does nothing anymore. */
@Deprecated("Ardoise : la langue par app se règle dans les réglages système.")
@Suppress("UnusedReceiverParameter")
fun Application.checkUseEnglish() = Unit
