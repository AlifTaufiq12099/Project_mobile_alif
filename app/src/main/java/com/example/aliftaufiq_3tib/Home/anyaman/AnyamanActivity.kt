package com.example.aliftaufiq_3tib.Home.anyaman

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.databinding.ActivityAnyamanBinding
import com.google.android.material.tabs.TabLayoutMediator

class AnyamanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnyamanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAnyamanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Katalog Anyaman"
            subtitle = "Pilih berdasarkan bahan & teknik"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val tabsAdapter = anyamanadapter(this)
        binding.viewPager.adapter = tabsAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Alam"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_home)
                }
                1 -> {
                    tab.text = "Buatan"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_edit)
                }
                2 -> {
                    tab.text = "Tunggal"
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_more)
                }
            }
        }.attach()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
