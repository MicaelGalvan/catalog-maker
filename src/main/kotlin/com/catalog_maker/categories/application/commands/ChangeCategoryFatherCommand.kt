package com.catalog_maker.categories.application.commands

data class ChangeCategoryFatherCommand(
    val categoryId: String,
    val newParentId: String,
)
