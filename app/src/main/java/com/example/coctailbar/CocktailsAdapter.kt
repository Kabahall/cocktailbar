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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CocktailsAdapter(
    private val onCocktailClick: (Cocktail) -> Unit,
    private val onCocktailLongClick: (Cocktail) -> Unit,
    private val onFavoriteClick: (Cocktail, Boolean) -> Unit
) : ListAdapter<Cocktail, CocktailsAdapter.CocktailViewHolder>(DiffCallback) {

    private var favoritesSet: Set<Long> = emptySet()

    fun updateFavorites(favorites: List<Cocktail>) {
        favoritesSet = favorites.map { it.id }.toSet()
        notifyDataSetChanged()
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

        private var imageLoadJob: Job? = null
        private var currentCocktailId: Long = -1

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

            binding.ivFavorite.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val cocktail = getItem(position)
                    val isCurrentlyFavorite = favoritesSet.contains(cocktail.id)
                    // Мгновенно меняем иконку
                    updateFavoriteIcon(!isCurrentlyFavorite)
                    onFavoriteClick(cocktail, !isCurrentlyFavorite)
                }
            }
        }

        fun bind(cocktail: Cocktail) {
            // Отменяем предыдущую загрузку изображения
            imageLoadJob?.cancel()
            currentCocktailId = cocktail.id

            binding.tvName.text = cocktail.name
            binding.tvInstructions.text = cocktail.instructions
            binding.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery) // placeholder

            // Устанавливаем иконку избранного
            val isFavorite = favoritesSet.contains(cocktail.id)
            updateFavoriteIcon(isFavorite)

            // Загружаем картинку
            imageLoadJob = CoroutineScope(Dispatchers.IO).launch {
                try {
                    val bitmap = CocktailNetwork.downloadImage(cocktail.imageUrl)
                    withContext(Dispatchers.Main) {
                        // Проверяем что ViewHolder все еще отображает тот же коктейль
                        if (adapterPosition != RecyclerView.NO_POSITION &&
                            currentCocktailId == cocktail.id) {
                            bitmap?.let {
                                binding.ivPhoto.setImageBitmap(it)
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Игнорируем ошибки (в основном отмену корутины)
                }
            }
        }

        private fun updateFavoriteIcon(isFavorite: Boolean) {
            val resourceId = if (isFavorite) {
                R.drawable.ic_heart_filled
            } else {
                R.drawable.ic_heart
            }
            binding.ivFavorite.setImageResource(resourceId)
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