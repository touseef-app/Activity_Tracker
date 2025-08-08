package com.example.weatec.features.categories.navigation

import kotlinx.serialization.Serializable

@Serializable object CategoryGraph

@Serializable object CategoriesList

@Serializable object CategoryListFilter

@Serializable object AddCategory

@Serializable data class UpdateCategory(val category: String)
