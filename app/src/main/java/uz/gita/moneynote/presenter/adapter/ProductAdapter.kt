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
            binding.txtProductName.text = item.name
            binding.txtProductWiegth.text = "${item.count} kg"

            val index = bindingAdapterPosition % bgColors.size
            val colorInt = Color.parseColor(strokeColors[index])
            val bgColorInt = Color.parseColor(bgColors[index])

            val bgDrawable = binding.rootLayout.background as? android.graphics.drawable.GradientDrawable
            bgDrawable?.let {
                it.setColor(bgColorInt)
                it.setStroke(4, colorInt)
            }

            val checkDrawable = binding.viewCheckBox.background as? android.graphics.drawable.GradientDrawable
            checkDrawable?.setStroke(4, colorInt)

            if (item.isBought) {
                binding.txtProductName.apply {
                    paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    setTextColor(Color.parseColor("#888888"))
                }
                binding.imgCheckMark.apply {
                    visibility = View.VISIBLE
                    setColorFilter(colorInt)
                }
            } else {
                binding.txtProductName.apply {
                    paintFlags = paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    setTextColor(Color.parseColor("#333333"))
                }
                binding.imgCheckMark.visibility = View.GONE
            }

            binding.rootLayout.setOnClickListener {
                onPayClick?.invoke(item)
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