package com.catalog_maker.products.api.dtos

data class ListProductDto(
    val id: Long?,
    val name: String,
    val description: String,
    val images: List<ImageDto>
)