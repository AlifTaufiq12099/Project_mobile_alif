package com.example.aliftaufiq_3tib.Home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.ProdukImageResolver
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ItemProdukPopulerBinding

data class PopularProdukItem(
    val produk: Produk,
    val soldCount: Int
)

class PopularProdukAdapter(
    private val onItemClick: (Produk) -> Unit,
    private val onAddToCart: (Produk) -> Unit
) : RecyclerView.Adapter<PopularProdukAdapter.PopularViewHolder>() {

    private val items = mutableListOf<PopularProdukItem>()

    inner class PopularViewHolder(val binding: ItemProdukPopulerBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = ItemProdukPopulerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        val entry = items[position]
        val item = entry.produk
        with(holder.binding) {
            tvNama.text = item.nama
            tvHarga.text = item.harga.toRupiah()
            tvKategori.text = item.kategori ?: item.pengrajin ?: "Kriya Nusantara"
            tvBadge.text = if (entry.soldCount > 0) {
                "Terjual ${entry.soldCount}"
            } else {
                "Populer"
            }

            Glide.with(holder.itemView.context)
                .load(ProdukImageResolver.resolve(item.nama, item.kategori, item.gambarUrl))
                .placeholder(R.drawable.prod_tas_rotan)
                .error(R.drawable.prod_tas_rotan)
                .centerCrop()
                .into(imgProduk)

            btnTambah.setOnClickListener {
                it.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(110).start()
                }.start()
                onAddToCart(item)
            }
            root.setOnClickListener { onItemClick(item) }

            // Animasi halus munculnya kartu
            root.alpha = 0f
            root.translationY = 24f
            root.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setStartDelay((position * 55L).coerceAtMost(280L))
                .start()
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<PopularProdukItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
