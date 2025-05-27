package com.catalog_maker.products.api.dtos

import com.catalog_maker.products.domain.models.Product

data class ProductDto(val id: Long, val name: String, val description: String, val imageUrls: List<String>) {
    companion object {
        fun from(p: Product) = ProductDto(
            id          = p.id!!,
            name        = p.name,
            description = p.description,
            imageUrls   = p.images?.map { it.url } ?: emptyList()
        )
    }
}
