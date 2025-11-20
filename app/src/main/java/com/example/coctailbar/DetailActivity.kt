package com.example.cocktailbar

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cocktailbar.databinding.ActivityDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var database: AppDatabase
    private var cocktailId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        database = AppDatabase.getDatabase(this)

        getIntentData()
        setupUI()
        checkIfFavorite()
    }

    private fun getIntentData() {
        cocktailId = intent.getStringExtra("COCKTAIL_ID")
        val name = intent.getStringExtra("COCKTAIL_NAME") ?: "Неизвестно"
        val imageUrl = intent.getStringExtra("COCKTAIL_IMAGE") ?: ""
        val instructions = intent.getStringExtra("COCKTAIL_INSTRUCTIONS") ?: "Нет инструкции"

        binding.tvName.text = name
        binding.tvInstructions.text = instructions

        // Загрузка картинки
        lifecycleScope.launch {
            val bitmap = CocktailNetwork.downloadImage(imageUrl)
            bitmap?.let { binding.ivCocktail.setImageBitmap(it) }
        }
    }

    private fun setupUI() {
        binding.btnDelete.setOnClickListener {
            cocktailId?.let { id ->
                lifecycleScope.launch(Dispatchers.IO) {
                    val cocktail = database.cocktailDao().getById(id)
                    cocktail?.let {
                        database.cocktailDao().delete(it)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@DetailActivity, "Удалено из избранного", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
            }
        }
    }

    private fun checkIfFavorite() {
        cocktailId?.let { id ->
            lifecycleScope.launch(Dispatchers.IO) {
                val cocktail = database.cocktailDao().getById(id)
                withContext(Dispatchers.Main) {
                    binding.btnDelete.visibility = if (cocktail != null) View.VISIBLE else View.GONE
                }
            }
        }
    }
}