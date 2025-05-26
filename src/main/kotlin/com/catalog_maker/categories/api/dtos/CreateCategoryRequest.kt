package com.catalog_maker.categories.api.dtos

data class CreateCategoryRequest(
    val name: String,
    val order: Int,
    val parentId: String? = null
)