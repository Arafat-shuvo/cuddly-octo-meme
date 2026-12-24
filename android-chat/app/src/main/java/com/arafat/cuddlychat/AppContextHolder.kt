package com.arafat.cuddlychat

import android.app.Application
import android.content.Context

/**
 * Firebase initialization needs an application context. CuddlyChatApplication
 * exposes it without retaining an Activity reference.
 */
class CuddlyChatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.context = applicationContext
    }
}

object AppContextHolder {
    lateinit var context: Context
        internal set
}
