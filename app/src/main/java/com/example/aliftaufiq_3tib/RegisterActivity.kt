package com.example.aliftaufiq_3tib

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aliftaufiq_3tib.Message.TutorialMessageActivity
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.RegisterRequest
import com.example.aliftaufiq_3tib.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var logoFloatAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        playEntranceAnimations()

        binding.tvSudahPunyaAkun.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            bounceClick(it)
            registerAccount()
        }
    }

    private fun playEntranceAnimations() {
        binding.cardLogo.apply {
            alpha = 0f
            scaleX = 0.7f
            scaleY = 0.7f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(500)
                .setInterpolator(OvershootInterpolator(1.3f))
                .withEndAction {
                    logoFloatAnimator = ObjectAnimator.ofFloat(this, View.TRANSLATION_Y, 0f, -8f).apply {
                        duration = 1800
                        repeatMode = ValueAnimator.REVERSE
                        repeatCount = ValueAnimator.INFINITE
                        interpolator = AccelerateDecelerateInterpolator()
                        start()
                    }
                }
                .start()
        }

        animateFadeSlideUp(binding.tvTitleRegister, delay = 120)
        animateFadeSlideUp(binding.tvSubtitleRegister, delay = 200)
        animateFadeSlideUp(binding.cardFormRegister, delay = 260, distance = 80f)
    }

    private fun animateFadeSlideUp(view: View, delay: Long, distance: Float = 40f) {
        view.alpha = 0f
        view.translationY = distance
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(480)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun bounceClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(80)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }
            .start()
    }

    private fun shakeForm() {
        ObjectAnimator.ofFloat(
            binding.cardFormRegister,
            View.TRANSLATION_X,
            0f, -18f, 18f, -12f, 12f, -6f, 6f, 0f
        ).apply {
            duration = 420
            start()
        }
    }

    private fun registerAccount() {
        val nama = binding.edtNama.text.toString().trim()
        val email = binding.edtEmail.text.toString().trim().lowercase()
        val password = binding.edtPassword.text.toString()
        val confirmPassword = binding.edtConfirmPassword.text.toString()

        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            shakeForm()
            Toast.makeText(this, "Nama, email, dan kata sandi wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            shakeForm()
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            shakeForm()
            Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            shakeForm()
            Toast.makeText(this, "Konfirmasi kata sandi tidak cocok", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Mendaftar..."

        lifecycleScope.launch {
            try {
                val existing = RetrofitClient.userService.getUserByEmail(
                    apiKey = RetrofitClient.API_KEY,
                    emailFilter = "eq.$email"
                )
                if (existing.isNotEmpty()) {
                    resetButton()
                    shakeForm()
                    Toast.makeText(
                        this@RegisterActivity,
                        "Email sudah terdaftar, silakan langsung login",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val response = RetrofitClient.userService.registerUser(
                    apiKey = RetrofitClient.API_KEY,
                    body = RegisterRequest(
                        nama = nama,
                        email = email,
                        password = password
                    )
                )

                if (response.isSuccessful) {
                    getSharedPreferences(TutorialMessageActivity.PREF_GUIDE, MODE_PRIVATE)
                        .edit()
                        .putString(TutorialMessageActivity.KEY_PENDING_EMAIL, email)
                        .putBoolean("seen_$email", false)
                        .apply()

                    Toast.makeText(
                        this@RegisterActivity,
                        "Pendaftaran berhasil! Silakan login.",
                        Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                        putExtra("registered_email", email)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                    finish()
                } else {
                    resetButton()
                    shakeForm()
                    val err = response.errorBody()?.string()
                    Log.e("REGISTER", "HTTP ${response.code()}: $err")
                    Toast.makeText(
                        this@RegisterActivity,
                        "Gagal daftar (${response.code()}). Pastikan tabel users sudah dibuat di Supabase.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                resetButton()
                shakeForm()
                Log.e("REGISTER", "Error saat daftar", e)
                Toast.makeText(
                    this@RegisterActivity,
                    "Gagal terhubung ke server: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun resetButton() {
        binding.btnRegister.isEnabled = true
        binding.btnRegister.text = "Daftar Sekarang"
    }

    override fun onDestroy() {
        logoFloatAnimator?.cancel()
        super.onDestroy()
    }
}
