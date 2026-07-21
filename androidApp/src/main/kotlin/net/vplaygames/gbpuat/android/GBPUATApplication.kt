package net.vplaygames.gbpuat.android

import android.app.Application
import net.vplaygames.gbpuat.client.ApiClientInitializer

class GBPUATApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClientInitializer.initialize(this)
    }
}
