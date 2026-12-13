package com.example.aliftaufiq_3tib

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aliftaufiq_3tib.Message.TutorialMessageActivity
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private var logoFloatAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        intent.getStringExtra("registered_email")?.let { email ->
            binding.edtusername.setText(email)
        }

        playEntranceAnimations()

        binding.tvDaftar.setOnClickListener {
            bounceClick(it)
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnlogin.setOnClickListener {
            bounceClick(it)
            handleLogin()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra("registered_email")?.let { email ->
            binding.edtusername.setText(email)
        }
    }

    private fun playEntranceAnimations() {
        // Logo pop-in + floating halus
        binding.cardLogo.apply {
            alpha = 0f
            scaleX = 0.7f
            scaleY = 0.7f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(550)
                .setInterpolator(OvershootInterpolator(1.3f))
                .withEndAction { startLogoFloating() }
                .start()
        }

        // Title & subtitle fade + slide-up
        animateFadeSlideUp(binding.textView, delay = 140)
        animateFadeSlideUp(binding.tvSubtitleLogin, delay = 220)

        // Form card slide-up halus
        animateFadeSlideUp(binding.cardForm, delay = 300, distance = 80f)
    }

    private fun startLogoFloating() {
        logoFloatAnimator = ObjectAnimator.ofFloat(binding.cardLogo, View.TRANSLATION_Y, 0f, -10f).apply {
            duration = 1800
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun animateFadeSlideUp(view: View, delay: Long, distance: Float = 45f) {
        view.alpha = 0f
        view.translationY = distance
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(500)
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
            binding.cardForm,
            View.TRANSLATION_X,
            0f, -18f, 18f, -12f, 12f, -6f, 6f, 0f
        ).apply {
            duration = 420
            start()
        }
    }

    private fun handleLogin() {
        val input = binding.edtusername.text.toString().trim()
        val pass = binding.edtpassword.text.toString()

        if (input.isEmpty() || pass.isEmpty()) {
            shakeForm()
            Toast.makeText(this, "Email/username dan kata sandi wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnlogin.isEnabled = false
        binding.btnlogin.text = "Memeriksa..."

        lifecycleScope.launch {
            try {
                val users = RetrofitClient.userService.getUserByEmail(
                    apiKey = RetrofitClient.API_KEY,
                    emailFilter = "eq.${input.lowercase()}"
                )
                val matched = users.firstOrNull { it.password == pass }
                if (matched != null) {
                    saveSessionAndOpenHome(
                        userId = matched.id,
                        nama = matched.nama,
                        email = matched.email,
                        noHp = matched.noHp.orEmpty(),
                        alamat = matched.alamat.orEmpty()
                    )
                    return@launch
                }
            } catch (e: Exception) {
                Log.w("LOGIN", "Cek Supabase gagal, lanjut ke fallback lokal", e)
            }

            // Fallback login lokal (mode demo lama: username == password)
            if (input == pass) {
                saveSessionAndOpenHome(
                    userId = -1L,
                    nama = input,
                    email = if (input.contains("@")) input else "",
                    noHp = "",
                    alamat = ""
                )
            } else {
                binding.btnlogin.isEnabled = true
                binding.btnlogin.text = "Masuk ➔"
                shakeForm()
                AlertDialog.Builder(this@LoginActivity)
                    .setTitle("Login Gagal")
                    .setMessage("Email/username atau kata sandi salah. Belum punya akun? Silakan klik Buat Akun Baru.")
                    .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                    .show()
            }
        }
    }

    private fun saveSessionAndOpenHome(
        userId: Long,
        nama: String,
        email: String,
        noHp: String,
        alamat: String
    ) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        sharedPref.edit()
            .putBoolean("isLogin", true)
            .putLong("user_id", userId)
            .putString("username", nama)
            .putString("email", email)
            .putString("no_hp", noHp)
            .putString("alamat", alamat)
            .apply()

        val guidePref = getSharedPreferences(TutorialMessageActivity.PREF_GUIDE, MODE_PRIVATE)
        val guideKey = email.ifBlank { nama }.trim().lowercase()
        val pendingEmail = guidePref.getString(TutorialMessageActivity.KEY_PENDING_EMAIL, null)
        val hasSeenGuide = guidePref.getBoolean("seen_$guideKey", false)
        val shouldShowGuide = (pendingEmail != null && pendingEmail == email.lowercase()) ||
            (userId > 0L && !hasSeenGuide)

        val nextIntent = if (shouldShowGuide) {
            Intent(this, TutorialMessageActivity::class.java).apply {
                putExtra("user", nama)
                putExtra(TutorialMessageActivity.EXTRA_GUIDE_KEY, guideKey)
            }
        } else {
            Intent(this, BaseActivity::class.java).apply {
                putExtra("user", nama)
            }
        }
        startActivity(nextIntent)
        finish()
    }

    override fun onDestroy() {
        logoFloatAnimator?.cancel()
        super.onDestroy()
    }
}
