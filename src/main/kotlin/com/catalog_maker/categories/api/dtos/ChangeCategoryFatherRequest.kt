package com.catalog_maker.categories.api.dtos

data class ChangeCategoryFatherRequest(
    val categoryId: String,
    val newParentId: String
)