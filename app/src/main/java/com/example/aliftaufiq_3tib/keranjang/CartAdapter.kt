package com.example.aliftaufiq_3tib.keranjang

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.ProdukImageResolver
import com.example.aliftaufiq_3tib.data.entity.CartEntity
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ItemCartBinding

class CartAdapter(
    private val items: List<CartEntity>,
    private val onDelete: (CartEntity) -> Unit,
    private val onPlus: (CartEntity) -> Unit,
    private val onMinus: (CartEntity) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvName.text = item.productName
            tvPrice.text = "${item.price.toRupiah()} / pcs"
            tvQty.text = item.quantity.toString()
            tvSubtotal.text = (item.price * item.quantity).toRupiah()

            Glide.with(holder.itemView.context)
                .load(ProdukImageResolver.resolve(item.productName, null, item.imageUrl))
                .placeholder(R.drawable.prod_tas_rotan)
                .error(R.drawable.prod_tas_rotan)
                .centerCrop()
                .into(imgProduct)

            btnPlus.setOnClickListener {
                bounce(it)
                onPlus(item)
            }
            btnMinus.setOnClickListener {
                bounce(it)
                onMinus(item)
            }
            btnDelete.setOnClickListener {
                bounce(it)
                onDelete(item)
            }
        }
    }

    private fun bounce(view: View) {
        view.animate().scaleX(0.88f).scaleY(0.88f).setDuration(70).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
        }.start()
    }

    override fun getItemCount(): Int = items.size
}
