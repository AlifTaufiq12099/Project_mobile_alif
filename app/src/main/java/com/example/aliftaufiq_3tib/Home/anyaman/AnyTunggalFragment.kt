package com.example.aliftaufiq_3tib.Home.anyaman

import android.os.Bundle
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aliftaufiq_3tib.Home.ProdukDetailActivity
import com.example.aliftaufiq_3tib.data.api.RetrofitClient
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.databinding.FragmentAnyTunggalBinding
import kotlinx.coroutines.launch

class AnyTunggalFragment : Fragment() {

    private var _binding: FragmentAnyTunggalBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProdukAdapter
    private var allProduk: List<Produk> = emptyList()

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
        adapter = ProdukAdapter { selectedItem ->
            startActivity(ProdukDetailActivity.createIntent(requireContext(), selectedItem))
        }
        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = this@AnyTunggalFragment.adapter
        }
        binding.etSearchProduk.doAfterTextChanged { text ->
            filterProduk(text?.toString().orEmpty())
        }
        loadProduk()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadProduk()
    }

    private fun loadProduk() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val produk = RetrofitClient.service.getProduk(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                allProduk = produk
                filterProduk(binding.etSearchProduk.text?.toString().orEmpty())
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat produk",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun filterProduk(query: String) {
        if (_binding == null) return
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            allProduk
        } else {
            allProduk.filter { item ->
                item.nama.lowercase().contains(q) ||
                    item.kategori.orEmpty().lowercase().contains(q) ||
                    item.pengrajin.orEmpty().lowercase().contains(q) ||
                    item.deskripsi.orEmpty().lowercase().contains(q)
            }
        }
        adapter.updateData(filtered)
        binding.tvEmptySearch.visibility = if (filtered.isEmpty() && q.isNotEmpty()) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvProducts.adapter = null
        _binding = null
    }
}
