package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.VoleApp
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            VoleApp()
        }
    }

    private fun configureAppCheck(context: Context, intent: Intent?) {
        val appCheckProvider = DebugAppCheckProviderFactory.getInstance()
        Firebase.appCheck.installAppCheckProviderFactory(appCheckProvider)
    }
}
