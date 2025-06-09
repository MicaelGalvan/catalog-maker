package com.catalog_maker.products.api.dtos

import com.catalog_maker.categories.domain.models.Category

data class ListProductDto(
    val id: Long?,
    var name: String,
    var description: String?,
    var images: List<ImageDto>,
    val categories: List<Category>? = emptyList()
)