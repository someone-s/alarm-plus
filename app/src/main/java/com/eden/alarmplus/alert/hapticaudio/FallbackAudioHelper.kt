package com.eden.alarmplus.alert.hapticaudio

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.eden.alarmplus.R

fun getFallbackAudioUri(context: Context): Uri = with(context.resources) {
    val resourceId = R.raw.fallbackaudio
    Uri.Builder()
        .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
        .authority(getResourcePackageName(resourceId))
        .appendPath(getResourceTypeName(resourceId))
        .appendPath(getResourceEntryName(resourceId))
        .build()
}