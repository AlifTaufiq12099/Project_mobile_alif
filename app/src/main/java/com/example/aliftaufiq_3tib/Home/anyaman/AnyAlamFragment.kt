package com.example.aliftaufiq_3tib.Home.anyaman

import com.example.aliftaufiq_3tib.data.model.Produk

class AnyAlamFragment : BaseAnyamanTabFragment() {

    override val tabTitle: String = "Anyaman Alam"
    override val tabDescription: String =
        "Kerajinan anyaman dari bahan alami seperti rotan, pandan, bambu, dan eceng gondok."
    override val emptyMessage: String =
        "Belum ada produk Anyaman Alam di katalog."

    override fun filterForTab(allProduk: List<Produk>): List<Produk> {
        val naturalKeywords = listOf("alam", "rotan", "pandan", "bambu", "eceng", "mendong")
        val excludedKeywords = listOf("buatan", "sintetis", "plastik", "tunggal")

        return allProduk.filter { item ->
            val combined = "${item.kategori.orEmpty()} ${item.nama} ${item.deskripsi.orEmpty()}".lowercase()
            val isExcluded = excludedKeywords.any { combined.contains(it) }
            val isNatural = naturalKeywords.any { combined.contains(it) } ||
                item.kategori.orEmpty().trim().equals("anyaman", ignoreCase = true)
            isNatural && !isExcluded
        }
    }
}
