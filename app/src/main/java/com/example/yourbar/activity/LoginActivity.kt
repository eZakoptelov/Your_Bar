package com.example.yourbar.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.yourbar.R
import com.example.yourbar.profile.ProfileManager
import kotlin.random.Random

class LoginActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_IS_ADMIN = "is_admin"
        const val EXTRA_PROFILE_NAME = "profile_name"
    }

    private lateinit var ivBackground: ImageView
    private lateinit var tvWelcome: TextView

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

    private val bgQueue = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Прозрачные системные панели
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Android 10+: убираем принудительный контраст навигационной панели
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContentView(R.layout.activity_login)

        ivBackground = findViewById(R.id.ivBackground)
        tvWelcome = findViewById(R.id.tvWelcome)

        pickRandomBackground()

        // Проверяем профиль
        val profileName = ProfileManager.getProfileName(this)

        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 6..11 -> "Доброе утро"
            in 12..17 -> "Доброго дня"
            in 18..24 -> "Доброго вечера"
            else -> "Доброй ночи"
        }

        if (profileName != null) {
            ProfileManager.updateLastLogin(this)
            tvWelcome.text = "$greeting,\n$profileName"
        } else {
            tvWelcome.text = greeting
        }
        tvWelcome.visibility = android.view.View.VISIBLE

        // Авто-вход через 2 секунды
        ivBackground.postDelayed({
            startMainActivity(false, profileName)
        }, 2500)
    }

    private fun pickRandomBackground() {
        if (bgQueue.isEmpty()) {
            // Заполняем очередь всеми картинками и перемешиваем
            bgQueue.addAll(bgImages.toList())
            bgQueue.shuffle()
        }
        val nextBg = bgQueue.removeAt(0)
        ivBackground.setImageResource(nextBg)
    }

    private fun startMainActivity(isAdmin: Boolean, profileName: String?) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(EXTRA_IS_ADMIN, isAdmin)
        if (profileName != null) intent.putExtra(EXTRA_PROFILE_NAME, profileName)
        startActivity(intent)
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
