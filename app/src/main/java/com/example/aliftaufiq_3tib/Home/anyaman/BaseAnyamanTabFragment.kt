package com.example.aliftaufiq_3tib.Home.anyaman

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aliftaufiq_3tib.Home.ProdukDetailActivity
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.databinding.FragmentAnyTunggalBinding
import kotlinx.coroutines.launch

abstract class BaseAnyamanTabFragment : Fragment() {

    private var _binding: FragmentAnyTunggalBinding? = null
    protected val binding get() = _binding!!

    private lateinit var adapter: ProdukAdapter
    private var tabProducts: List<Produk> = emptyList()

    abstract val tabTitle: String
    abstract val tabDescription: String
    abstract val emptyMessage: String

    abstract fun filterForTab(allProduk: List<Produk>): List<Produk>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnyTunggalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvTabInfoTitle.text = tabTitle
        binding.tvTabInfoDesc.text = tabDescription

        adapter = ProdukAdapter { selectedItem ->
            startActivity(ProdukDetailActivity.createIntent(requireContext(), selectedItem))
        }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@BaseAnyamanTabFragment.adapter
        }

        binding.etSearchProduk.doAfterTextChanged { text ->
            applySearch(text?.toString().orEmpty())
        }

        loadProduk()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadProduk()
    }

    private fun loadProduk() {
        viewLifecycleOwner.lifecycleScope.launch {
            if (_binding == null) return@launch
            if (tabProducts.isEmpty()) {
                binding.progressProduk.visibility = View.VISIBLE
                binding.tvEmptySearch.visibility = View.GONE
            }
            try {
                val allProduk = RetrofitClient.service.getProduk(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                binding.progressProduk.visibility = View.GONE
                tabProducts = filterForTab(allProduk)
                applySearch(binding.etSearchProduk.text?.toString().orEmpty())
            } catch (e: Exception) {
                if (_binding != null) {
                    binding.progressProduk.visibility = View.GONE
                    if (tabProducts.isEmpty()) {
                        binding.tvEmptySearch.text = "Gagal memuat produk. Periksa koneksi internet."
                        binding.tvEmptySearch.visibility = View.VISIBLE
                    }
                    Toast.makeText(requireContext(), "Gagal memuat produk", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun applySearch(query: String) {
        if (_binding == null) return
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            tabProducts
        } else {
            tabProducts.filter { item ->
                item.nama.lowercase().contains(q) ||
                    item.kategori.orEmpty().lowercase().contains(q) ||
                    item.pengrajin.orEmpty().lowercase().contains(q) ||
                    item.deskripsi.orEmpty().lowercase().contains(q)
            }
        }

        adapter.updateData(filtered)
        if (filtered.isEmpty()) {
            binding.tvEmptySearch.text = if (q.isEmpty()) emptyMessage else "Produk \"$query\" tidak ditemukan"
            binding.tvEmptySearch.visibility = View.VISIBLE
        } else {
            binding.tvEmptySearch.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvProducts.adapter = null
        _binding = null
    }
}
