package com.catalog_maker.categories.api.dtos

data class CategoryNode(
    val id: String,
    val name: String,
    val children: MutableList<CategoryNode>
)
