package com.catalog_maker.products.application.commands

data class AssignCategoryToProductCommand(
    val productId: Long,
    val categoryIds: List<String>
)