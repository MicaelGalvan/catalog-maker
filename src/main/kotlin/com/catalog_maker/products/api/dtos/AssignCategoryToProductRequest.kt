package com.catalog_maker.products.api.dtos

data class AssignCategoryToProductRequest(
    val productId: Long,
    val categoryId: Long
)