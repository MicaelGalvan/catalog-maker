package com.catalog_maker.categories.application.commands

data class CreateCategoryCommand(
    val name: String,
    val order: Int = 100,
    val parentId: String? = null,
)
