package com.xier.powermesh

import android.app.Application
import com.xier.powermesh.network.ConnectionLogger

class PowerMeshApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        ConnectionLogger.initialize(this)
    }
}