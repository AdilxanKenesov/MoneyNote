package uz.gita.moneynote.presenter.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uz.gita.moneynote.R
import uz.gita.moneynote.data.networking.response.CategoriesResponse
import uz.gita.moneynote.databinding.ItemCardProductBinding

class CategoryAdapter : ListAdapter<CategoriesResponse, CategoryAdapter.ViewHolder>(CategoryDiff) {

    private val colors = listOf("#2AFF07", "#2196F3", "#FF5722", "#9C27B0", "#FFC107")
    private val images = listOf(R.drawable.ic_img_menu1, R.drawable.ic_img_menu2, R.drawable.ic_img_menu3)

    inner class ViewHolder(private val binding: ItemCardProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CategoriesResponse) {
            binding.txtProduct.text = item.name

            val color = Color.parseColor(colors[adapterPosition % colors.size])
            val image = images[adapterPosition % images.size]

            binding.root.strokeColor = color
            binding.txtProduct.setTextColor(color)
            binding.imgProduct.setImageResource(image)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemCardProductBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object CategoryDiff : DiffUtil.ItemCallback<CategoriesResponse>() {
        override fun areItemsTheSame(oldItem: CategoriesResponse, newItem: CategoriesResponse) = oldItem.name == newItem.name
        override fun areContentsTheSame(oldItem: CategoriesResponse, newItem: CategoriesResponse) = oldItem == newItem
    }
}