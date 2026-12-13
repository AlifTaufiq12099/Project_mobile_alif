package com.example.aliftaufiq_3tib.Message

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.aliftaufiq_3tib.BaseActivity
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.databinding.ActivityTutorialMessageBinding

class TutorialMessageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTutorialMessageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTutorialMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val fragmentsList = listOf(
            Tutorial1Fragment(),
            Tutorial2Fragment(),
            Tutorial3Fragment()
        )
        val adapter = TutorialFragmentAdapter(this, fragmentsList)
        binding.tutorialMessageViewPager.adapter = adapter
        binding.dotIndicator.attachTo(binding.tutorialMessageViewPager)

        binding.tutorialMessageViewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    val isLast = position == fragmentsList.lastIndex
                    binding.btnNext.text = if (isLast) "Mulai Jelajah ➔" else "Lanjut ➔"
                    binding.btnSkip.visibility = if (isLast) View.INVISIBLE else View.VISIBLE
                }
            }
        )

        binding.btnNext.setOnClickListener {
            val current = binding.tutorialMessageViewPager.currentItem
            if (current < fragmentsList.lastIndex) {
                binding.tutorialMessageViewPager.currentItem = current + 1
            } else {
                finishGuideAndGoHome()
            }
        }

        binding.btnSkip.setOnClickListener {
            finishGuideAndGoHome()
        }
    }

    private fun finishGuideAndGoHome() {
        val guideKey = intent.getStringExtra(EXTRA_GUIDE_KEY).orEmpty()
        val guidePref = getSharedPreferences(PREF_GUIDE, MODE_PRIVATE)
        guidePref.edit().apply {
            if (guideKey.isNotBlank()) {
                putBoolean("seen_$guideKey", true)
            }
            remove(KEY_PENDING_EMAIL)
        }.apply()

        val userName = intent.getStringExtra("user")
        val homeIntent = Intent(this, BaseActivity::class.java).apply {
            if (userName != null) putExtra("user", userName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val PREF_GUIDE = "app_guide_pref"
        const val KEY_PENDING_EMAIL = "pending_guide_email"
        const val EXTRA_GUIDE_KEY = "extra_guide_key"
    }
}
