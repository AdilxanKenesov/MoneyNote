package uz.gita.moneynote.presenter.adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uz.gita.moneynote.data.model.PorductUIData
import uz.gita.moneynote.databinding.ItemProductSelectedBinding

class ProductAdapter : ListAdapter<PorductUIData, ProductAdapter.ViewHolder>(ProductDiff) {

    private var onPayClick: ((PorductUIData) -> Unit)? = null

    private val bgColors = listOf("#EEFFEC", "#E9F5FE", "#FFF4E5", "#F3E5F5")
    private val strokeColors = listOf("#2AFF07", "#2196F3", "#FF5722", "#9C27B0")

    fun setOnPayClickListener(block: (PorductUIData) -> Unit) {
        onPayClick = block
    }

    inner class ViewHolder(private val binding: ItemProductSelectedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PorductUIData) {
            val pos = bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return // Xavfsizlik uchun

            binding.txtProductName.text = item.name
            binding.txtProductWiegth.text = "${item.count} kg"

            // Ranglarni hisoblash
            val index = pos % bgColors.size
            val colorInt = Color.parseColor(strokeColors[index])
            val bgColorInt = Color.parseColor(bgColors[index])

            // MUHIM: Background-ni to'g'ri o'zgartirish
            binding.rootLayout.apply {
                // Agar selector ishlatgan bo'lsangiz, background-ni yangitdan yarating yoki
                // shunchaki rangini o'zgartiring
                val shape = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 12f // XML-dagi burchak radiusi bilan bir xil qiling
                    setColor(bgColorInt)
                    setStroke(4, colorInt)
                }
                background = shape

                // Click listener
                setOnClickListener {
                    android.util.Log.d("CHECK_CLICK", "Adapter: Item bosildi! ID: ${item.id}, Name: ${item.name}")
                    onPayClick?.invoke(item)
                }
            }

            // Qolgan Checkbox va Strike-thru kodi...
            val checkShape = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 8f
                setStroke(4, colorInt)
            }
            binding.viewCheckBox.background = checkShape

            // IsBought mantiqi (o'zgarishsiz qoladi)
            if (item.isBought) {
                binding.txtProductName.paintFlags = binding.txtProductName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.txtProductName.setTextColor(Color.parseColor("#888888"))
                binding.imgCheckMark.apply {
                    visibility = View.VISIBLE
                    setColorFilter(colorInt)
                }
            } else {
                binding.txtProductName.paintFlags = binding.txtProductName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.txtProductName.setTextColor(Color.parseColor("#333333"))
                binding.imgCheckMark.visibility = View.GONE
            }
        }
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemProductSelectedBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object ProductDiff : DiffUtil.ItemCallback<PorductUIData>() {
        override fun areItemsTheSame(oldItem: PorductUIData, newItem: PorductUIData) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: PorductUIData, newItem: PorductUIData) = oldItem == newItem
    }
}