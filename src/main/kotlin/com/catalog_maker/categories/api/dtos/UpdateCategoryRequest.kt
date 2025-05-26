package com.catalog_maker.categories.api.dtos


data class UpdateCategoryRequest(
    val name: String,
    val order: Int
)