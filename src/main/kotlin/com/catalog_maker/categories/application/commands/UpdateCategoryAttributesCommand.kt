package com.catalog_maker.categories.application.commands

data class UpdateCategoryAttributesCommand(
    val categoryId: String,
    val attributes: Map<String, String>
)