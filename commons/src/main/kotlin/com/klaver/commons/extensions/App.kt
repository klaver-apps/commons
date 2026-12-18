package com.klaver.commons.extensions

import android.app.Application

/** The language is set in the system settings (per-app language); does nothing anymore. */
@Deprecated("The per-app language is set in the system settings.")
@Suppress("UnusedReceiverParameter")
fun Application.checkUseEnglish() = Unit
