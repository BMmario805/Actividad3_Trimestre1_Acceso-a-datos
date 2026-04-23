package com.example.login.util

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseInitializer {

    fun initialize(context: Context): Boolean {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            return true
        }

        return runCatching {
            FirebaseApp.initializeApp(context) != null
        }.getOrDefault(false)
    }

    fun hasValidConfig(context: Context): Boolean {
        val googleAppId = context.resources.getIdentifier(
            "google_app_id",
            "string",
            context.packageName
        )

        if (googleAppId == 0) {
            return false
        }

        return context.getString(googleAppId).isNotBlank()
    }
}
