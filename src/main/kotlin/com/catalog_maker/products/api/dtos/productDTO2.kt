package com.catalog_maker.products.api.dtos

import com.catalog_maker.categories.domain.models.Category

data class productDTO2(
    val id: Long?,
    val name: String,
    val description: String,
    val images: List<ImageDto>,
    val categories: List<Category>? = emptyList()
)