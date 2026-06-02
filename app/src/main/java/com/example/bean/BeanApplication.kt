package com.example.bean

import android.app.Application

/**
 * 应用 Application 类
 */
class BeanApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: BeanApplication
            private set
    }
}
