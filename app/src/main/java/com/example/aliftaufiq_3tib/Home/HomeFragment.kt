package com.example.aliftaufiq_3tib.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aliftaufiq_3tib.Home.Pertemuan5.WebViewActivity
import com.example.aliftaufiq_3tib.Home.anyaman.AnyamanActivity
import com.example.aliftaufiq_3tib.Home.pengrajin.PengrajinAdapter
import com.example.aliftaufiq_3tib.Home.pengrajin.PengrajinDetailActivity
import com.example.aliftaufiq_3tib.Home.pengrajin.PengrajinRepository
import com.example.aliftaufiq_3tib.activity_detail
import com.example.aliftaufiq_3tib.data.AppDatabase
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.entity.CartEntity
import com.example.aliftaufiq_3tib.data.model.Pesanan
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var popularAdapter: PopularProdukAdapter
    private var allEnrichedProducts: List<PopularProdukItem> = emptyList()
    private var popularProducts: List<PopularProdukItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateGreeting()
        setupPopularRecyclerView()
        setupPengrajinRecyclerView()
        setupListeners()
        playHomeEntranceAnimations()
        loadPopularProduk()
    }

    private fun setupPengrajinRecyclerView() {
        val pengrajinAdapter = PengrajinAdapter(PengrajinRepository.listPengrajin) { pengrajin ->
            startActivity(PengrajinDetailActivity.createIntent(requireContext(), pengrajin.id))
        }
        binding.rvPengrajinPopuler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pengrajinAdapter
        }
    }

    private fun playHomeEntranceAnimations() {
        val views = listOf(
            binding.headerContainer,
            binding.gridMenu,
            binding.cardRekomendasi3,
            binding.rvPengrajinPopuler
        )
        views.forEachIndexed { index, v ->
            v.alpha = 0f
            v.translationY = 28f
            v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 70L)
                .setDuration(380)
                .start()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            updateGreeting()
            loadPopularProduk()
        }
    }

    private fun updateGreeting() {
        val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val user = sharedPref.getString("username", "Pengguna").orEmpty().ifBlank { "Pengguna" }
        binding.textView3.text = "Halo, $user!"
    }

    private fun setupPopularRecyclerView() {
        popularAdapter = PopularProdukAdapter(
            onItemClick = { produk ->
                startActivity(ProdukDetailActivity.createIntent(requireContext(), produk))
            },
            onAddToCart = { produk ->
                addToCart(produk)
            }
        )
        binding.rvProdukPopuler.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = popularAdapter
        }
    }

    private fun setupListeners() {
        binding.btnlihat.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_BATIK_TENUN
                )
            )
        }

        binding.btnUkiran.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_UKIRAN_KAYU
                )
            )
        }

        binding.btnAnyaman.setOnClickListener {
            startActivity(Intent(requireContext(), AnyamanActivity::class.java))
        }

        binding.btnKeramik.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_KERAMIK
                )
            )
        }

        binding.btnPerhiasan.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_PERHIASAN
                )
            )
        }

        binding.btnLainnya.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_LAINNYA
                )
            )
        }

        binding.btnLihatSemua.setOnClickListener {
            startActivity(
                KategoriProdukActivity.createIntent(
                    requireContext(),
                    KategoriProdukActivity.KATEGORI_LAINNYA
                )
            )
        }

        binding.btnlihatweb.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.tvEmptyPopuler.setOnClickListener {
            loadPopularProduk()
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearch.setText("")
        }

        binding.etSearch.doAfterTextChanged { text ->
            val query = text?.toString().orEmpty()
            binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
            applySearchFilter(query)
        }
    }

    private fun loadPopularProduk() {
        viewLifecycleOwner.lifecycleScope.launch {
            if (_binding == null) return@launch
            if (popularProducts.isEmpty()) {
                binding.progressPopuler.visibility = View.VISIBLE
                binding.tvEmptyPopuler.visibility = View.GONE
            }

            try {
                val allProduk = RetrofitClient.service.getProduk(RetrofitClient.API_KEY)
                val allPesanan = runCatching {
                    RetrofitClient.pesananService.getPesanan(RetrofitClient.API_KEY)
                }.getOrDefault(emptyList())

                if (_binding == null) return@launch

                val soldMap = countSoldFromPesanan(allPesanan)
                allEnrichedProducts = allProduk.map { produk ->
                    val fromOrders = soldMap[produk.nama.trim().lowercase()] ?: 0
                    val totalSold = maxOf(produk.terjual ?: 0, fromOrders)
                    PopularProdukItem(produk = produk, soldCount = totalSold)
                }

                val onlyPopular = allEnrichedProducts
                    .filter { it.soldCount > 0 || it.produk.isPopuler == true }
                    .sortedWith(
                        compareByDescending<PopularProdukItem> { it.soldCount }
                            .thenByDescending { it.produk.isPopuler == true }
                            .thenByDescending { it.produk.id }
                    )
                    .take(6)

                popularProducts = if (onlyPopular.isNotEmpty()) {
                    onlyPopular
                } else {
                    allEnrichedProducts.take(4)
                }

                binding.progressPopuler.visibility = View.GONE
                applySearchFilter(binding.etSearch.text?.toString().orEmpty())
            } catch (e: Exception) {
                if (_binding == null) return@launch
                binding.progressPopuler.visibility = View.GONE
                if (popularProducts.isEmpty()) {
                    binding.tvEmptyPopuler.text = "Gagal memuat produk. Ketuk untuk coba lagi."
                    binding.tvEmptyPopuler.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun countSoldFromPesanan(pesananList: List<Pesanan>): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        val itemPattern = Regex("""^(.+?)\s*x(\d+)$""", RegexOption.IGNORE_CASE)

        for (pesanan in pesananList) {
            val raw = pesanan.produk.orEmpty()
            if (raw.isBlank() || raw == "-") continue

            raw.split(",").forEach { part ->
                val trimmed = part.trim()
                val match = itemPattern.matchEntire(trimmed)
                if (match != null) {
                    val nameKey = match.groupValues[1].trim().lowercase()
                    val qty = match.groupValues[2].toIntOrNull() ?: 1
                    counts[nameKey] = (counts[nameKey] ?: 0) + qty
                } else if (trimmed.isNotEmpty()) {
                    val nameKey = trimmed.lowercase()
                    counts[nameKey] = (counts[nameKey] ?: 0) + 1
                }
            }
        }
        return counts
    }

    private fun applySearchFilter(query: String) {
        if (_binding == null) return
        val q = query.trim().lowercase()

        val result = if (q.isEmpty()) {
            binding.tvTitlePopuler.text = "Produk Terlaris"
            binding.tvSubtitlePopuler.text = "Paling banyak diminati pembeli"
            popularProducts
        } else {
            binding.tvTitlePopuler.text = "Hasil Pencarian"
            binding.tvSubtitlePopuler.text = "Menampilkan produk untuk \"$query\""
            allEnrichedProducts.filter { entry ->
                entry.produk.nama.lowercase().contains(q) ||
                    entry.produk.kategori.orEmpty().lowercase().contains(q) ||
                    entry.produk.pengrajin.orEmpty().lowercase().contains(q) ||
                    entry.produk.deskripsi.orEmpty().lowercase().contains(q)
            }
        }

        popularAdapter.updateData(result)
        if (result.isEmpty()) {
            binding.rvProdukPopuler.visibility = View.GONE
            binding.tvEmptyPopuler.text = if (q.isEmpty()) {
                "Belum ada produk populer saat ini"
            } else {
                "Produk \"$query\" tidak ditemukan"
            }
            binding.tvEmptyPopuler.visibility = View.VISIBLE
        } else {
            binding.rvProdukPopuler.visibility = View.VISIBLE
            binding.tvEmptyPopuler.visibility = View.GONE
        }
    }

    private fun addToCart(item: Produk) {
        viewLifecycleOwner.lifecycleScope.launch {
            val db = AppDatabase.getInstance(requireContext())
            val existing = db.cartDao().findByProductName(item.nama)
            if (existing != null) {
                db.cartDao().update(existing.copy(quantity = existing.quantity + 1))
            } else {
                db.cartDao().insert(
                    CartEntity(
                        productName = item.nama,
                        price = item.harga,
                        imageUrl = item.gambarUrl ?: ""
                    )
                )
            }
            if (_binding != null) {
                Toast.makeText(
                    requireContext(),
                    "${item.nama} ditambahkan ke keranjang",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvProdukPopuler.adapter = null
        binding.rvPengrajinPopuler.adapter = null
        _binding = null
    }
}
