package com.sakleaw2.cocktailbar.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.cocktailbar.Cocktail
import com.example.cocktailbar.CocktailNetwork
import com.example.cocktailbar.R
import com.example.cocktailbar.databinding.ItemCocktailBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CocktailsAdapter(
    private val onCocktailClick: (Cocktail) -> Unit,
    private val onCocktailLongClick: (Cocktail) -> Unit,
    private val onFavoriteClick: (Cocktail, Boolean) -> Unit
) : ListAdapter<Cocktail, CocktailsAdapter.CocktailViewHolder>(DiffCallback) {

    private val adapterScope = CoroutineScope(Dispatchers.Main)
    private var favoritesSet: Set<Long> = emptySet()

    fun updateFavorites(favorites: List<Cocktail>) {
        favoritesSet = favorites.map { it.id }.toSet()
        notifyDataSetChanged()  // Обновляем все элементы
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CocktailViewHolder {
        val binding = ItemCocktailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CocktailViewHolder(binding)
    }
    override fun onBindViewHolder(holder: CocktailViewHolder, position: Int) {
        val cocktail = getItem(position)
        holder.bind(cocktail)
    }
    inner class CocktailViewHolder(private val binding: ItemCocktailBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onCocktailClick(getItem(position))
                }
            }

            binding.root.setOnLongClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onCocktailLongClick(getItem(position))
                    true
                } else {
                    false
                }
            }

            // Обработчик клика на иконку избранного
            binding.ivFavorite.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val cocktail = getItem(position)
                    val isCurrentlyFavorite = favoritesSet.contains(cocktail.id)
                    onFavoriteClick(cocktail, !isCurrentlyFavorite)
                }
            }
        }

        fun bind(cocktail: Cocktail) {
            binding.tvName.text = cocktail.name
            binding.tvInstructions.text = cocktail.instructions
            binding.ivPhoto.setImageBitmap(null)

            // Устанавливаем иконку избранного
            val isFavorite = favoritesSet.contains(cocktail.id)
            binding.ivFavorite.setImageResource(
                if (isFavorite) R.drawable.is_star_green else R.drawable.ic_heart
            )

            // Загружаем картинку
            adapterScope.launch {
                val bitmap = CocktailNetwork.downloadImage(cocktail.imageUrl)
                if (adapterPosition != RecyclerView.NO_POSITION &&
                    getItem(adapterPosition).id == cocktail.id) {
                    binding.ivPhoto.setImageBitmap(bitmap)
                }
            }
        }
    }
    companion object DiffCallback : DiffUtil.ItemCallback<Cocktail>() {
        override fun areItemsTheSame(oldItem: Cocktail, newItem: Cocktail): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Cocktail, newItem: Cocktail): Boolean {
            return oldItem == newItem
        }
    }
}