package com.example.aliftaufiq_3tib.Home.pengrajin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aliftaufiq_3tib.databinding.ItemPengrajinBinding

class PengrajinAdapter(
    private val items: List<Pengrajin>,
    private val onClick: (Pengrajin) -> Unit
) : RecyclerView.Adapter<PengrajinAdapter.PengrajinViewHolder>() {

    inner class PengrajinViewHolder(val binding: ItemPengrajinBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PengrajinViewHolder {
        val binding = ItemPengrajinBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PengrajinViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PengrajinViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            imgPengrajin.setImageResource(item.avatarRes)
            tvNamaPengrajin.text = item.nama
            tvDetailPengrajin.text = "${item.daerah} • ${item.keahlian}"
            tvRatingPengrajin.text = "★ ${item.rating} • ${item.produkUnggulan.size} produk unggulan"
            root.setOnClickListener {
                it.animate().scaleX(0.98f).scaleY(0.98f).setDuration(70).withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                }.start()
                onClick(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
