package com.catalog_maker.categories.application.commands

data class UpdateCategoryCommand(
    val categoryId: String,
    val order: Int,
    val name: String
)
