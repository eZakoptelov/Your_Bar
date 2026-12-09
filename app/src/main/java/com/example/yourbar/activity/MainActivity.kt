package com.example.yourbar.activity

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.yourbar.activity.navigation.YourBarNavHost
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.utils.Constants

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val isAdmin = intent.getBooleanExtra(Constants.EXTRA_IS_ADMIN, false)
        setContent {
            OriginalTheme { YourBarNavHost(this, isAdmin) }
        }
    }
}
