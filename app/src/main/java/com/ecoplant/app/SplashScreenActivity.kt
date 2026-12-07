package com.ecoplant.app

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.appcompat.app.AppCompatActivity
import com.ecoplant.app.databinding.ActivitySplashBinding
import com.ecoplant.app.education.TutorialActivity

class SplashScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("EcoPlantPrefs", MODE_PRIVATE)

        startSplashAnimation()

        Handler(Looper.getMainLooper()).postDelayed({
            val isTutorialDone = sharedPreferences.getBoolean("isTutorialDone", false)
            val isLoggedIn = sharedPreferences.getBoolean("isLogin", false)

            val intent = if (!isTutorialDone) {
                Intent(this, TutorialActivity::class.java)
            } else if (isLoggedIn) {
                Intent(this, DashboardActivity::class.java)
            } else {
                Intent(this, LoginEcoPlantActivity::class.java)
            }

            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2200)
    }

    private fun startSplashAnimation() {
        val animSet = AnimationSet(true)
        val alphaAnim = AlphaAnimation(0f, 1f).apply { duration = 1000 }
        val scaleAnim = ScaleAnimation(
            0.88f, 1.0f, 0.88f, 1.0f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply { duration = 1000 }

        animSet.addAnimation(alphaAnim)
        animSet.addAnimation(scaleAnim)

        binding.centerContainer.startAnimation(animSet)
        binding.layoutFooter.startAnimation(alphaAnim)
    }
}
