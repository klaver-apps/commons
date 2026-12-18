package com.klaver.commons.extensions

import android.app.Application

/** Ardoise : la langue se règle dans les réglages système (langue par app) ; ne fait plus rien. */
@Deprecated("Ardoise : la langue par app se règle dans les réglages système.")
@Suppress("UnusedReceiverParameter")
fun Application.checkUseEnglish() = Unit
