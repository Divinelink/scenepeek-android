package com.divinelink.core.commons.util

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

@ChecksSdkIntAtLeast(parameter = 0)
fun isBuildVersionAtLeast(version: Int): Boolean = Build.VERSION.SDK_INT >= version
