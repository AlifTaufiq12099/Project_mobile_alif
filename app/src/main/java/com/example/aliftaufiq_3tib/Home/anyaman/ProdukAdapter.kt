package com.example.aliftaufiq_3tib.Home.anyaman

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.data.model.Produk
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ItemProdukBinding

class ProdukAdapter(
    private val onItemClick: (Produk) -> Unit
) : RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder>() {

    private val items = mutableListOf<Produk>()

    inner class ProdukViewHolder(val binding: ItemProdukBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdukViewHolder {
        val binding = ItemProdukBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProdukViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProdukViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvNama.text = item.nama
            tvHarga.text = item.harga.toRupiah()
            tvKategori.text = item.kategori ?: item.pengrajin ?: "Kriya"
            Glide.with(holder.itemView.context)
                .load(item.gambarUrl)
                .into(imgProduk)
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Produk>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
