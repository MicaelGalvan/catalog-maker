package com.catalog_maker.products.application.commands

import com.catalog_maker.products.api.dtos.CategoryOrderDto

data class AssignCategoryToProductCommand(
    val productId: Long,
    val categories: List<CategoryOrderDto>
)