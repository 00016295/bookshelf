package com.example.bookshelf

import android.app.Application

class BookShelfApp : Application() {
    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory.create
    }
}
