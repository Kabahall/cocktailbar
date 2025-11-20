package com.example.cocktailbar

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cocktailbar.databinding.FragmentSearchBinding
import com.sakleaw2.cocktailbar.Adapter.CocktailsAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchFragment : Fragment(R.layout.fragment_search) {

    private lateinit var binding: FragmentSearchBinding
    private lateinit var adapter: CocktailsAdapter
    private lateinit var database: AppDatabase

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSearchBinding.bind(view)

        database = AppDatabase.getDatabase(requireContext())
        setupRecyclerView()
        setupClickListeners()
        observeFavorites()
        // Автоматический поиск при открытии
        performSearch("margarita")
    }

    private fun setupRecyclerView() {
        adapter = CocktailsAdapter(
            onCocktailClick = { cocktail ->
                openDetailActivity(cocktail)
            },
            onCocktailLongClick = { cocktail ->
                saveToFavorites(cocktail)
            },
            onFavoriteClick = { cocktail, shouldAdd ->
                if (shouldAdd) {
                    saveToFavorites(cocktail)
                } else {
                    removeFromFavorites(cocktail)
                }
            }
        )

        binding.rvCocktails.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SearchFragment.adapter
        }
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
            }
        }
    }
    private fun observeFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            database.cocktailDao().getAll().collect { favorites ->
                adapter.updateFavorites(favorites)
            }
        }
    }
    private fun setupClickListeners() {
        binding.btnSearch.setOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                performSearch(query)
            }
        }
    }
    private fun performSearch(query: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                val cocktails = withContext(Dispatchers.IO) {
                    CocktailNetwork.searchCocktails(query)
                }

                // Логируем результат
                println("Найдено коктейлей: ${cocktails.size}")
                cocktails.forEach { println("Коктейль: ${it.name}") }

                adapter.submitList(cocktails)

                if (cocktails.isEmpty()) {
                    Toast.makeText(requireContext(), "Коктейли не найдены", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Ошибка поиска: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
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
    private fun saveToFavorites(cocktail: Cocktail) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                database.cocktailDao().insert(cocktail)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Добавлено в избранное!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}