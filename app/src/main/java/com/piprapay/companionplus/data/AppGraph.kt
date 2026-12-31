package com.piprapay.companionplus.data

import android.content.Context
import androidx.room.Room

/** Minimal manual DI: initialized once from App.onCreate. */
object AppGraph {

    @Volatile
    private var context: Context? = null

    fun init(context: Context) {
        this.context = context.applicationContext
    }

    private fun ctx(): Context = context ?: error("AppGraph.init(context) was not called")

    val database: AppDatabase by lazy {
        Room.databaseBuilder(ctx(), AppDatabase::class.java, "companionplus.db")
            .fallbackToDestructiveMigration()  // v0.x queue only; safe to rebuild
            .build()
    }

    val api = PipraPayApi()

    val store: AppStore by lazy { AppStore(ctx().appDataStore, KeystoreKeyProvider.cipher) }
}
