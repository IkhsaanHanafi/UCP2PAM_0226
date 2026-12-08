package com.example.ucp2pam

import android.app.Application
import com.example.ucp2pam.data.ServiceLocator

class TernakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}