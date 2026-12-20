package com.example.aliftaufiq_3tib.keranjang

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.aliftaufiq_3tib.R
import com.example.aliftaufiq_3tib.data.model.Pesanan
import com.example.aliftaufiq_3tib.data.toRupiah
import com.example.aliftaufiq_3tib.databinding.ItemPesananBinding

class PesananAdapter : RecyclerView.Adapter<PesananAdapter.PesananViewHolder>() {

    private val items = mutableListOf<Pesanan>()
    // Menyimpan tahap simulasi per order id (0 = Packing, 1 = Truk OTW, 2 = Kurir OTW)
    private val stageOverrides = mutableMapOf<Long, Int>()

    inner class PesananViewHolder(val binding: ItemPesananBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var activeAnimator: AnimatorSet? = null

        fun stopAnimation() {
            activeAnimator?.cancel()
            activeAnimator = null
            binding.imgStatusAnim.apply {
                translationX = 0f
                translationY = 0f
                rotation = 0f
                scaleX = 1f
                scaleY = 1f
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PesananViewHolder {
        val binding = ItemPesananBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PesananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PesananViewHolder, position: Int) {
        val item = items[position]
        val stage = stageOverrides[item.id] ?: ((item.id % 3).toInt())

        with(holder.binding) {
            tvOrderId.text = "Pesanan #KRY-${item.id.toString().padStart(4, '0')}"
            tvTanggal.text = formatDate(item.createdAt)
            tvProduk.text = item.produk?.takeIf { it.isNotBlank() } ?: "-"
            val hpPart = item.noHp?.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            tvPembeli.text = "Penerima: ${item.namaPembeli}$hpPart"
            tvAlamat.text = "Alamat: ${item.alamat?.takeIf { it.isNotBlank() } ?: "-"}"

            val catatan = item.catatan?.trim().orEmpty()
            if (catatan.isNotEmpty()) {
                tvCatatan.text = "Catatan: $catatan"
                tvCatatan.visibility = View.VISIBLE
            } else {
                tvCatatan.visibility = View.GONE
            }

            tvTotal.text = item.total.toRupiah()

            applyStatusUIAndAnimation(holder, stage)

            val cycleStage = View.OnClickListener {
                val nextStage = (stage + 1) % 3
                stageOverrides[item.id] = nextStage
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    notifyItemChanged(pos)
                }
            }
            btnNextStatus.setOnClickListener(cycleStage)
            cardAnimTrack.setOnClickListener(cycleStage)
        }
    }

    private fun applyStatusUIAndAnimation(holder: PesananViewHolder, stage: Int) {
        holder.stopAnimation()
        val b = holder.binding
        val mutedColor = Color.parseColor("#A6988C")
        val doneColor = Color.parseColor("#5D4037")

        when (stage) {
            0 -> {
                // TAHAP 0: SEDANG DIKEMAS (PACKING)
                b.cardStatusBadge.setCardBackgroundColor(Color.parseColor("#FFF3E0"))
                b.tvStatus.setTextColor(Color.parseColor("#E65100"))
                b.tvStatus.text = "Sedang Dikemas"
                b.tvAnimDesc.text = "Pengrajin sedang mengemas pesananmu dengan aman..."
                b.imgStatusAnim.setImageResource(R.drawable.ic_status_packing)
                b.roadLine.visibility = View.INVISIBLE

                val lp = b.imgStatusAnim.layoutParams as FrameLayout.LayoutParams
                lp.gravity = Gravity.CENTER
                b.imgStatusAnim.layoutParams = lp

                b.tvStep1.text = "● Dikemas"
                b.tvStep1.setTextColor(Color.parseColor("#E65100"))
                b.tvStep1.setTypeface(null, Typeface.BOLD)
                b.tvStep2.text = "○ Dikirim Truk"
                b.tvStep2.setTextColor(mutedColor)
                b.tvStep2.setTypeface(null, Typeface.NORMAL)
                b.tvStep3.text = "○ Kurir OTW"
                b.tvStep3.setTextColor(mutedColor)
                b.tvStep3.setTypeface(null, Typeface.NORMAL)

                startPackingAnimation(holder)
            }
            1 -> {
                // TAHAP 1: DALAM PERJALANAN (TRUK OTW)
                b.cardStatusBadge.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
                b.tvStatus.setTextColor(Color.parseColor("#1565C0"))
                b.tvStatus.text = "Dalam Perjalanan"
                b.tvAnimDesc.text = "Paket sedang diangkut truk ekspedisi menuju kotamu..."
                b.imgStatusAnim.setImageResource(R.drawable.ic_status_truck)
                b.roadLine.visibility = View.VISIBLE

                val lp = b.imgStatusAnim.layoutParams as FrameLayout.LayoutParams
                lp.gravity = Gravity.BOTTOM or Gravity.START
                b.imgStatusAnim.layoutParams = lp

                b.tvStep1.text = "✓ Dikemas"
                b.tvStep1.setTextColor(doneColor)
                b.tvStep1.setTypeface(null, Typeface.NORMAL)
                b.tvStep2.text = "● Dikirim Truk"
                b.tvStep2.setTextColor(Color.parseColor("#1565C0"))
                b.tvStep2.setTypeface(null, Typeface.BOLD)
                b.tvStep3.text = "○ Kurir OTW"
                b.tvStep3.setTextColor(mutedColor)
                b.tvStep3.setTypeface(null, Typeface.NORMAL)

                startDrivingAnimation(holder, durationMs = 3000L, bounceHeight = -5f)
            }
            else -> {
                // TAHAP 2: DENGAN KURIR (KURIR OTW)
                b.cardStatusBadge.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
                b.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                b.tvStatus.text = "Kurir OTW"
                b.tvAnimDesc.text = "Kurir sedang mengantarkan paket menuju alamatmu!"
                b.imgStatusAnim.setImageResource(R.drawable.ic_status_courier)
                b.roadLine.visibility = View.VISIBLE

                val lp = b.imgStatusAnim.layoutParams as FrameLayout.LayoutParams
                lp.gravity = Gravity.BOTTOM or Gravity.START
                b.imgStatusAnim.layoutParams = lp

                b.tvStep1.text = "✓ Dikemas"
                b.tvStep1.setTextColor(doneColor)
                b.tvStep1.setTypeface(null, Typeface.NORMAL)
                b.tvStep2.text = "✓ Dikirim Truk"
                b.tvStep2.setTextColor(doneColor)
                b.tvStep2.setTypeface(null, Typeface.NORMAL)
                b.tvStep3.text = "● Kurir OTW"
                b.tvStep3.setTextColor(Color.parseColor("#2E7D32"))
                b.tvStep3.setTypeface(null, Typeface.BOLD)

                startDrivingAnimation(holder, durationMs = 2000L, bounceHeight = -8f)
            }
        }
    }

    private fun startPackingAnimation(holder: PesananViewHolder) {
        val target = holder.binding.imgStatusAnim
        val bounceY = ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, 0f, -12f, 0f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
        }
        val wobble = ObjectAnimator.ofFloat(target, View.ROTATION, -7f, 7f, -7f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
        }
        val scaleX = ObjectAnimator.ofFloat(target, View.SCALE_X, 1f, 1.08f, 1f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
        }
        val scaleY = ObjectAnimator.ofFloat(target, View.SCALE_Y, 1f, 0.94f, 1f).apply {
            duration = 900
            repeatCount = ValueAnimator.INFINITE
        }
        holder.activeAnimator = AnimatorSet().apply {
            playTogether(bounceY, wobble, scaleX, scaleY)
            start()
        }
    }

    private fun startDrivingAnimation(holder: PesananViewHolder, durationMs: Long, bounceHeight: Float) {
        val container = holder.binding.animStageContainer
        val target = holder.binding.imgStatusAnim
        container.post {
            val travelDistance = (container.width - target.width).coerceAtLeast(180).toFloat()
            val moveX = ObjectAnimator.ofFloat(target, View.TRANSLATION_X, 0f, travelDistance).apply {
                duration = durationMs
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.RESTART
                interpolator = LinearInterpolator()
            }
            val engineBounce = ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, 0f, bounceHeight, 0f).apply {
                duration = 280
                repeatCount = ValueAnimator.INFINITE
                interpolator = AccelerateDecelerateInterpolator()
            }
            holder.activeAnimator?.cancel()
            holder.activeAnimator = AnimatorSet().apply {
                playTogether(moveX, engineBounce)
                start()
            }
        }
    }

    override fun onViewRecycled(holder: PesananViewHolder) {
        holder.stopAnimation()
        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Pesanan>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    private fun formatDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Baru saja"
        return isoDate.take(10)
    }
}
