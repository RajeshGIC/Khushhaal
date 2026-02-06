package com.field.app.Project.Utils

import android.content.Context
import android.provider.Settings

object DeviceUtil {

    fun getDeviceIMEI(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "UNKNOWN"
    }
}
