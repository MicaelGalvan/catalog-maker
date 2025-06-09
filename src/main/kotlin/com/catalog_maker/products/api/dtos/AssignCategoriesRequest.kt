package com.catalog_maker.products.api.dtos

data class AssignCategoriesRequest(
    val productId: Long,
    val categories: List<CategoryOrderDto>
)