package com.example.yourbar.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.yourbar.R
import com.example.yourbar.activity.compose.LoginScreen
import com.example.yourbar.activity.compose.welcomeMessage
import com.example.yourbar.core.compose.OriginalTheme
import com.example.yourbar.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Calendar

class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModel()

    private val bgImages = intArrayOf(
        R.drawable.bg_login, R.drawable.bg_login1,
        R.drawable.bg_login2, R.drawable.bg_login3,
        R.drawable.bg_login4, R.drawable.bg_login5,
        R.drawable.bg_login6, R.drawable.bg_login7,
        R.drawable.bg_login8, R.drawable.bg_login9,
        R.drawable.bg_login10, R.drawable.bg_login11,
        R.drawable.bg_login12, R.drawable.bg_login13,
        R.drawable.bg_login15, R.drawable.bg_login16,
        R.drawable.bg_login14
    )

    private var backgroundId = R.drawable.bg_login

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.navigationBarColor = Color.TRANSPARENT
        window.statusBarColor = Color.TRANSPARENT
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.isNavigationBarContrastEnforced = false

        // The original queue was shuffled once per activity, then read once.
        backgroundId = savedInstanceState?.getInt(BACKGROUND_ID)
            ?.takeIf { it in bgImages } ?: bgImages.random()

        val profileName = viewModel.resolveProfileName()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val message = welcomeMessage(hour, profileName)
        if (profileName != null) viewModel.updateLastLogin()

        setContent { OriginalTheme { LoginScreen(backgroundId, message) } }

        lifecycleScope.launch {
            delay(2500L)
            startMainActivity(false, profileName)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(BACKGROUND_ID, backgroundId)
        super.onSaveInstanceState(outState)
    }

    private fun startMainActivity(isAdmin: Boolean, profileName: String?) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(Constants.EXTRA_IS_ADMIN, isAdmin)
        if (profileName != null) intent.putExtra(Constants.EXTRA_PROFILE_NAME, profileName)
        startActivity(intent)
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private companion object {
        const val BACKGROUND_ID = "login_background_id"
    }
}
