package com.example.cocktailbar


fun Cocktail.toEntity(): Cocktail {
    return Cocktail(
        id = this.id,
        name = this.name,
        instructions = this.instructions,
        imageUrl = this.imageUrl
    )
}

fun Cocktail.toCocktail(): Cocktail {
    return Cocktail(
        id = this.id,
        name = this.name,
        instructions = this.instructions,
        imageUrl = this.imageUrl
    )
}