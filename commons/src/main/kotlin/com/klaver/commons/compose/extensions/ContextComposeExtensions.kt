package com.klaver.commons.compose.extensions

import android.content.Context
import com.klaver.commons.helpers.BaseConfig

val Context.config: BaseConfig get() = BaseConfig.newInstance(applicationContext)
