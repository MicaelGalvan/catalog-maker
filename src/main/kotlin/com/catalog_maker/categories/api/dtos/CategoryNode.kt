package com.catalog_maker.categories.api.dtos

data class CategoryNode(
    val id: String,
    val name: String,
    val sortOrder: Int? = null,
    val children: MutableList<CategoryNode>
)
