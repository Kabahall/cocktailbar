package com.example.cocktailbar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cocktailbar.databinding.FragmentFavoritesBinding
import com.sakleaw2.cocktailbar.Adapter.CocktailsAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private lateinit var binding: FragmentFavoritesBinding
    private lateinit var adapter: CocktailsAdapter
    private lateinit var database: AppDatabase

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFavoritesBinding.bind(view)

        database = AppDatabase.getDatabase(requireContext())
        setupRecyclerView()
        observeFavorites()
    }

    private fun setupRecyclerView() {
        adapter = CocktailsAdapter(
            onCocktailClick = { cocktail ->
                openDetailActivity(cocktail)
            },
            onCocktailLongClick = { cocktail ->
                removeFromFavorites(cocktail)
            },
            onFavoriteClick = { cocktail, shouldAdd ->
                // В избранном фрагменте только удаление
                if (!shouldAdd) {
                    removeFromFavorites(cocktail)
                }
            }
        )

        binding.rvFavorites.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@FavoritesFragment.adapter
        }
    }

    private fun observeFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            database.cocktailDao().getAll().collect { favorites ->
                println("Избранные: ${favorites.size}")
                adapter.submitList(favorites)
                adapter.updateFavorites(favorites) // ← ОБНОВЛЯЕМ СТАТУС ИЗБРАННОГО

                if (favorites.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.rvFavorites.visibility = View.GONE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvFavorites.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun openDetailActivity(cocktail: Cocktail) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("COCKTAIL_ID", cocktail.id)
            putExtra("COCKTAIL_NAME", cocktail.name)
            putExtra("COCKTAIL_INSTRUCTIONS", cocktail.instructions)
            putExtra("COCKTAIL_IMAGE_URL", cocktail.imageUrl)
        }
        startActivity(intent)
    }

    private fun removeFromFavorites(cocktail: Cocktail) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                database.cocktailDao().deleteById(cocktail.id)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Удалено из избранного", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}