package com.example.aliftaufiq_3tib.Home.pengrajin

import androidx.annotation.DrawableRes
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.model.Produk

data class Pengrajin(
    val id: Int,
    val nama: String,
    val namaPendek: String,
    val daerah: String,
    val keahlian: String,
    val rating: String,
    val pengalaman: String,
    val bio: String,
    @DrawableRes val avatarRes: Int,
    val produkUnggulan: List<Produk>
)

object PengrajinRepository {

    val listPengrajin: List<Pengrajin> = listOf(
        Pengrajin(
            id = 1,
            nama = "Pak Made Sukarta",
            namaPendek = "Pak Made",
            daerah = "Ubud, Bali",
            keahlian = "Ukiran Kayu & Anyaman Rotan",
            rating = "4.9",
            pengalaman = "18 tahun",
            bio = "Maestro kriya asal Ubud yang memadukan teknik ukir tradisional Bali dan anyaman rotan berkualitas ekspor.",
            avatarRes = R.drawable.pakmade,
            produkUnggulan = listOf(
                Produk(101, "Tas Anyaman Rotan Bali", 285000, "Anyaman Alam", "Tas rotan bulat khas Ubud dengan finishing alami dan tali kulit asli.", "https://picsum.photos/seed/made1/400/300", "Pak Made Sukarta"),
                Produk(102, "Topeng Ukir Kayu Jati", 350000, "Ukiran Kayu", "Topeng tradisional Bali diukir tangan dari kayu jati pilihan.", "https://picsum.photos/seed/made2/400/300", "Pak Made Sukarta"),
                Produk(103, "Nampan Rotan Motif Klasik", 145000, "Anyaman Tunggal", "Nampan saji anyaman rotan kuat dan estetik untuk ruang makan.", "https://picsum.photos/seed/made3/400/300", "Pak Made Sukarta")
            )
        ),
        Pengrajin(
            id = 2,
            nama = "Bu Sari Dewi",
            namaPendek = "Bu Sari",
            daerah = "Lombok, NTB",
            keahlian = "Anyaman Pandan & Ketak",
            rating = "4.8",
            pengalaman = "12 tahun",
            bio = "Pengrajin anyaman pandan dan ketak khas Lombok yang terkenal dengan detail anyaman halus dan rapi.",
            avatarRes = R.drawable.siti,
            produkUnggulan = listOf(
                Produk(201, "Topi Pandan Pantai", 95000, "Anyaman Alam", "Topi anyaman daun pandan ringan, adem, dan cocok untuk wisata pantai.", "https://picsum.photos/seed/sari1/400/300", "Bu Sari Dewi"),
                Produk(202, "Keranjang Ketak Serbaguna", 165000, "Anyaman Alam", "Keranjang penyimpanan dari rumput ketak asli Lombok yang tahan lama.", "https://picsum.photos/seed/sari2/400/300", "Bu Sari Dewi"),
                Produk(203, "Tatakan Gelas Pandan (Set 6)", 65000, "Anyaman Tunggal", "Set 6 tatakan gelas motif anyaman tunggal natural.", "https://picsum.photos/seed/sari3/400/300", "Bu Sari Dewi")
            )
        ),
        Pengrajin(
            id = 3,
            nama = "Pak Hendra Wijaya",
            namaPendek = "Pak Hendra",
            daerah = "Cirebon, Jawa Barat",
            keahlian = "Anyaman Rotan Sintetis",
            rating = "4.8",
            pengalaman = "15 tahun",
            bio = "Spesialis furnitur dan dekorasi anyaman rotan sintetis tahan cuaca untuk hunian modern.",
            avatarRes = R.drawable.pakhendra,
            produkUnggulan = listOf(
                Produk(301, "Keranjang Rotan Sintetis", 145000, "Anyaman Buatan", "Keranjang anyaman sintetis tahan air untuk indoor maupun outdoor.", "https://picsum.photos/seed/hendra1/400/300", "Pak Hendra Wijaya"),
                Produk(302, "Pot Tanaman Anyam Modern", 130000, "Anyaman Buatan", "Cover pot tanaman minimalis dari rotan sintetis anti jamur.", "https://picsum.photos/seed/hendra2/400/300", "Pak Hendra Wijaya"),
                Produk(303, "Kotak Tisu Anyam Elegan", 85000, "Anyaman Buatan", "Kotak tisu anyaman sintetis warna cokelat hangat.", "https://picsum.photos/seed/hendra3/400/300", "Pak Hendra Wijaya")
            )
        ),
        Pengrajin(
            id = 4,
            nama = "Bu Rina Kusuma",
            namaPendek = "Bu Rina",
            daerah = "Pekalongan, Jawa Tengah",
            keahlian = "Batik Tulis & Tali Kur",
            rating = "4.9",
            pengalaman = "10 tahun",
            bio = "Memadukan keindahan motif batik pesisir dengan tas rajut tali kur modern buatan tangan.",
            avatarRes = R.drawable.yohana,
            produkUnggulan = listOf(
                Produk(401, "Tas Tali Kur Handmade", 175000, "Anyaman Buatan", "Tas selempang tali kur motif daun dengan furing batik Pekalongan.", "https://picsum.photos/seed/rina1/400/300", "Bu Rina Kusuma"),
                Produk(402, "Kain Batik Tulis Mega Mendung", 320000, "Batik & Tenun", "Batik tulis asli katun primisima dengan pewarnaan ramah lingkungan.", "https://picsum.photos/seed/rina2/400/300", "Bu Rina Kusuma"),
                Produk(403, "Dompet Rajut Etnik", 90000, "Anyaman Buatan", "Dompet tangan praktis dengan motif rajut kuat dan elegan.", "https://picsum.photos/seed/rina3/400/300", "Bu Rina Kusuma")
            )
        ),
        Pengrajin(
            id = 5,
            nama = "Pak Bambang Sutrisno",
            namaPendek = "Pak Bambang",
            daerah = "Jepara, Jawa Tengah",
            keahlian = "Ukiran Kayu Jati",
            rating = "4.9",
            pengalaman = "22 tahun",
            bio = "Pengrajin generasi ketiga asal Jepara yang menghasilkan ukiran kayu jati tua bernilai seni tinggi.",
            avatarRes = R.drawable.alif,
            produkUnggulan = listOf(
                Produk(501, "Hiasan Dinding Ukir Relief", 420000, "Ukiran Kayu", "Panel ukir motif flora khas Jepara dari kayu jati solid.", "https://picsum.photos/seed/bambang1/400/300", "Pak Bambang Sutrisno"),
                Produk(502, "Kotak Perhiasan Kayu Jati", 195000, "Ukiran Kayu", "Kotak penyimpanan perhiasan berukir halus dengan lapisan beludru.", "https://picsum.photos/seed/bambang2/400/300", "Pak Bambang Sutrisno")
            )
        ),
        Pengrajin(
            id = 6,
            nama = "Bu Nyoman Lestari",
            namaPendek = "Bu Nyoman",
            daerah = "Celuk, Gianyar Bali",
            keahlian = "Perhiasan Perak Tradisional",
            rating = "4.8",
            pengalaman = "11 tahun",
            bio = "Perajin perak Celuk yang menciptakan perhiasan halus berkarakter etnik kontemporer.",
            avatarRes = R.drawable.bunyoman,
            produkUnggulan = listOf(
                Produk(601, "Cincin Perak Motif Jawan", 210000, "Perhiasan", "Cincin perak 925 asli buatan tangan dengan detail butiran jawan.", "https://picsum.photos/seed/nyoman1/400/300", "Bu Nyoman Lestari"),
                Produk(602, "Anting Perak Daun Bali", 185000, "Perhiasan", "Anting perak ringan bermotif daun tropis khas Bali.", "https://picsum.photos/seed/nyoman2/400/300", "Bu Nyoman Lestari")
            )
        ),
        Pengrajin(
            id = 7,
            nama = "Pak Agus Pranoto",
            namaPendek = "Pak Agus",
            daerah = "Kasongan, Yogyakarta",
            keahlian = "Keramik & Gerabah",
            rating = "4.8",
            pengalaman = "16 tahun",
            bio = "Pengrajin keramik Kasongan yang memproduksi cangkir, vas, dan guci tanah liat berglazur natural.",
            avatarRes = R.drawable.pakmade,
            produkUnggulan = listOf(
                Produk(701, "Cangkir Keramik Kasongan", 75000, "Keramik", "Cangkir kopi tanah liat bakar suhu tinggi dengan glazur cokelat hangat.", "https://picsum.photos/seed/agus1/400/300", "Pak Agus Pranoto"),
                Produk(702, "Vas Bunga Gerabah Terracotta", 160000, "Keramik", "Vas gerabah minimalis buatan tangan cocok untuk bunga kering.", "https://picsum.photos/seed/agus2/400/300", "Pak Agus Pranoto")
            )
        ),
        Pengrajin(
            id = 8,
            nama = "Bu Ratna Wulandari",
            namaPendek = "Bu Ratna",
            daerah = "Sumba Timur, NTT",
            keahlian = "Kain Tenun Ikat",
            rating = "5.0",
            pengalaman = "14 tahun",
            bio = "Penenun tradisional Sumba yang menggunakan pewarna alam dari akar mengkudu dan daun nila.",
            avatarRes = R.drawable.siti,
            produkUnggulan = listOf(
                Produk(801, "Kain Tenun Ikat Sumba", 550000, "Batik & Tenun", "Tenun ikat asli motif kuda dan marapu dengan pewarna alami.", "https://picsum.photos/seed/ratna1/400/300", "Bu Ratna Wulandari"),
                Produk(802, "Syal Tenun Etnik NTT", 180000, "Batik & Tenun", "Syal tenun tangan lembut cocok dipadukan dengan busana formal maupun kasual.", "https://picsum.photos/seed/ratna2/400/300", "Bu Ratna Wulandari")
            )
        ),
        Pengrajin(
            id = 9,
            nama = "Pak Dedi Kurniawan",
            namaPendek = "Pak Dedi",
            daerah = "Tasikmalaya, Jawa Barat",
            keahlian = "Anyaman Bambu & Mendong",
            rating = "4.7",
            pengalaman = "13 tahun",
            bio = "Pengrajin sentra Rajapolah Tasikmalaya yang memproduksi aneka anyaman bambu dan tikar mendong.",
            avatarRes = R.drawable.pakdedi,
            produkUnggulan = listOf(
                Produk(901, "Bakul Anyaman Bambu Klasik", 115000, "Anyaman Tunggal", "Bakul bambu awi tali dengan teknik anyaman tunggal yang kokoh.", "https://picsum.photos/seed/dedi1/400/300", "Pak Dedi Kurniawan"),
                Produk(902, "Tote Bag Mendong Natural", 140000, "Anyaman Alam", "Tas belanja ramah lingkungan dari anyaman rumput mendong Tasikmalaya.", "https://picsum.photos/seed/dedi2/400/300", "Pak Dedi Kurniawan")
            )
        ),
        Pengrajin(
            id = 10,
            nama = "Bu Maria Fransiska",
            namaPendek = "Bu Maria",
            daerah = "Toraja, Sulawesi Selatan",
            keahlian = "Ukiran & Tenun Toraja",
            rating = "4.9",
            pengalaman = "9 tahun",
            bio = "Pelestari motif Pa'ssura Toraja dalam bentuk dekorasi dinding ukir dan kain tenun khas.",
            avatarRes = R.drawable.yohana,
            produkUnggulan = listOf(
                Produk(1001, "Pajangan Ukir Motif Pa'ssura", 290000, "Ukiran Kayu", "Hiasan kayu bermotif ukiran khas Toraja dengan warna tradisional merah-hitam-emas.", "https://picsum.photos/seed/maria1/400/300", "Bu Maria Fransiska"),
                Produk(1002, "Taplak Meja Tenun Toraja", 215000, "Batik & Tenun", "Taplak meja tenun tangan motif geometris khas Toraja.", "https://picsum.photos/seed/maria2/400/300", "Bu Maria Fransiska")
            )
        )
    )

    fun getById(id: Int): Pengrajin? = listPengrajin.find { it.id == id }
}
