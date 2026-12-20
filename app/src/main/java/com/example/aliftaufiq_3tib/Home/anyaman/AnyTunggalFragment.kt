package com.example.aliftaufiq_3tib.Home.anyaman

import com.example.aliftaufiq_3tib.data.model.Produk

class AnyTunggalFragment : BaseAnyamanTabFragment() {

    override val tabTitle: String = "Anyaman Tunggal"
    override val tabDescription: String =
        "Koleksi teknik anyaman tunggal & motif klasik pilihan pengrajin Nusantara."
    override val emptyMessage: String =
        "Belum ada produk Anyaman Tunggal di katalog."

    override fun filterForTab(allProduk: List<Produk>): List<Produk> {
        val specificKeywords = listOf("tunggal", "klasik", "eksklusif", "limited")
        val matched = allProduk.filter { item ->
            val combined = "${item.kategori.orEmpty()} ${item.nama} ${item.deskripsi.orEmpty()}".lowercase()
            specificKeywords.any { combined.contains(it) }
        }
        // Fallback tampilkan semua produk anyaman jika belum ada yang ditandai khusus "Tunggal"
        return matched.ifEmpty { allProduk }
    }
}
