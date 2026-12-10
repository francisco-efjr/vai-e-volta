package com.example.vaivoltaapp.utils

import android.app.Application


class ApplicationVaieVolta : Application() {

    companion object {        
        lateinit var preference: PreferencesHelper
        var instance: Application? = null        
    }

    override fun onCreate() {
        super.onCreate()        
        preference = PreferencesHelper(this)
    }
}