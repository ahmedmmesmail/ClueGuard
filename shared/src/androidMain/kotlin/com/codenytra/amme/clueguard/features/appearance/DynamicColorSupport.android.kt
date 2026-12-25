package com.codenytra.amme.clueguard.features.appearance

import android.annotation.SuppressLint
import android.os.Build

@SuppressLint("AnnotateVersionCheck")
actual fun supportsDynamicColor(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S