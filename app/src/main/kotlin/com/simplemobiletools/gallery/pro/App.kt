package com.simplemobiletools.gallery.pro

import android.app.Application
import com.github.ajalt.reprint.core.Reprint
import com.google.android.material.color.DynamicColors
import com.simplemobiletools.commons.extensions.checkUseEnglish
import com.squareup.picasso.Downloader
import com.squareup.picasso.Picasso
import okhttp3.Request
import okhttp3.Response

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
        checkUseEnglish()
        Thread {
            Reprint.initialize(this)
            Picasso.setSingletonInstance(Picasso.Builder(this).downloader(object : Downloader {
                override fun load(request: Request) = Response.Builder().build()

                override fun shutdown() {}
            }).build())
        }.start()
    }
}
