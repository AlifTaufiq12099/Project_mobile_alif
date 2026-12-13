package com.example.aliftaufiq_3tib.profile

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.UpdateProfileRequest
import com.example.aliftaufiq_3tib.databinding.ActivityEditProfileBinding
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Edit Profil"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        binding.etNama.setText(sharedPref.getString("username", ""))
        binding.etEmail.setText(sharedPref.getString("email", ""))
        binding.etHp.setText(sharedPref.getString("no_hp", ""))
        binding.etAlamat.setText(sharedPref.getString("alamat", ""))

        binding.btnSimpan.setOnClickListener {
            saveProfile()
        }
    }

    private fun saveProfile() {
        val nama = binding.etNama.text.toString().trim()
        val email = binding.etEmail.text.toString().trim().lowercase()
        val noHp = binding.etHp.text.toString().trim()
        val alamat = binding.etAlamat.text.toString().trim()

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getLong("user_id", -1L)

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."

        lifecycleScope.launch {
            var syncedRemote = false
            if (userId > 0L) {
                try {
                    val response = RetrofitClient.userService.updateUser(
                        apiKey = RetrofitClient.API_KEY,
                        idFilter = "eq.$userId",
                        body = UpdateProfileRequest(
                            nama = nama,
                            email = email,
                            noHp = noHp,
                            alamat = alamat
                        )
                    )
                    syncedRemote = response.isSuccessful
                    if (!response.isSuccessful) {
                        Log.w("EDIT_PROFILE", "HTTP ${response.code()}: ${response.errorBody()?.string()}")
                    }
                } catch (e: Exception) {
                    Log.w("EDIT_PROFILE", "Gagal sync ke Supabase, simpan lokal saja", e)
                }
            }

            sharedPref.edit()
                .putString("username", nama)
                .putString("email", email)
                .putString("no_hp", noHp)
                .putString("alamat", alamat)
                .apply()

            val msg = if (userId > 0L && !syncedRemote) {
                "Profil disimpan di perangkat (sinkronisasi server tertunda)"
            } else {
                "Profil berhasil diperbarui"
            }
            Toast.makeText(this@EditProfileActivity, msg, Toast.LENGTH_SHORT).show()
            finish()
        }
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
