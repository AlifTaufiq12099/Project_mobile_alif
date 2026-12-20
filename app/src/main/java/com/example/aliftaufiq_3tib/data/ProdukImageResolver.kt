package com.example.aliftaufiq_3tib.data

import androidx.annotation.DrawableRes
import com.example.aliftaufiq_3tib.R

object ProdukImageResolver {

    /**
     * Mengembalikan URL asli jika sudah berupa URL produk valid (bukan placeholder picsum.photos),
     * atau fallback otomatis ke foto studio kerajinan lokal yang bervariasi sesuai nama/kategori produk.
     */
    fun resolve(nama: String, kategori: String? = null, gambarUrl: String? = null): Any {
        val url = gambarUrl?.trim().orEmpty()
        if (url.isNotEmpty() && !url.contains("picsum.photos", ignoreCase = true)) {
            return url
        }
        return drawableFor(nama, kategori)
    }

    @DrawableRes
    fun drawableFor(nama: String, kategori: String? = null): Int {
        val n = nama.lowercase()
        val k = kategori.orEmpty().lowercase()
        return when {
            // Anyaman (8 variasi foto berbeda)
            n.contains("topi") || n.contains("pandan") -> R.drawable.prod_topi_pandan
            n.contains("nampan") || n.contains("tatakan") -> R.drawable.prod_nampan_rotan
            n.contains("pot") || n.contains("tisu") -> R.drawable.prod_pot_anyam
            n.contains("dompet") || n.contains("rajut") -> R.drawable.prod_dompet_rajut
            n.contains("tali kur") -> R.drawable.prod_tas_talikur
            n.contains("tote") || n.contains("mendong") -> R.drawable.prod_tote_mendong
            n.contains("tas") -> R.drawable.prod_tas_rotan
            n.contains("keranjang") || n.contains("bakul") || n.contains("ketak") || n.contains("bambu") ->
                R.drawable.prod_keranjang_anyam

            // Keramik & Gerabah (variasi cangkir vs vas)
            n.contains("vas") || n.contains("gerabah") || n.contains("terracotta") -> R.drawable.prod_vas_gerabah
            n.contains("cangkir") -> R.drawable.cangkir
            k.contains("keramik") -> R.drawable.prod_keramik

            // Ukiran Kayu (variasi topeng vs relief/ukir)
            n.contains("topeng") -> R.drawable.topengukir
            n.contains("ukir") || n.contains("kayu") || n.contains("jati") || n.contains("pajangan") || k.contains("ukir") ->
                R.drawable.prod_ukiran_kayu

            // Batik & Tenun (variasi batik vs tenun)
            n.contains("tenun") || n.contains("syal") || n.contains("taplak") -> R.drawable.kaintenun
            n.contains("batik") || k.contains("batik") -> R.drawable.prod_batik_tenun

            // Perhiasan
            n.contains("perhiasan") || n.contains("perak") || n.contains("cincin") || n.contains("anting") || k.contains("perhiasan") ->
                R.drawable.prod_perhiasan_perak

            k.contains("anyaman") -> R.drawable.prod_tas_rotan
            else -> R.drawable.prod_tas_rotan
        }
    }
}
