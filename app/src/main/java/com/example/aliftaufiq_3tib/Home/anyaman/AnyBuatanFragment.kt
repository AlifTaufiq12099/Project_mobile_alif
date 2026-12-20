package com.example.aliftaufiq_3tib.Home.anyaman

import com.example.aliftaufiq_3tib.data.model.Produk

class AnyBuatanFragment : BaseAnyamanTabFragment() {

    override val tabTitle: String = "Anyaman Buatan"
    override val tabDescription: String =
        "Anyaman berbahan sintetis, tali kur, & daur ulang yang awet dan tahan air."
    override val emptyMessage: String =
        "Belum ada produk Anyaman Buatan. Tambahkan produk berkategori \"Anyaman Buatan\" di Supabase."

    override fun filterForTab(allProduk: List<Produk>): List<Produk> {
        val syntheticKeywords = listOf("buatan", "sintetis", "plastik", "tali", "daur ulang")
        return allProduk.filter { item ->
            val combined = "${item.kategori.orEmpty()} ${item.nama} ${item.deskripsi.orEmpty()}".lowercase()
            syntheticKeywords.any { combined.contains(it) }
        }
    }
}
