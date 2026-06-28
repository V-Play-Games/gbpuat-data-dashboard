package net.vplaygames.gbpuat.android

import android.app.Application
import net.vplaygames.gbpuat.android.data.ApiClient

class GBPUATApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.initialize(this)
    }
}
