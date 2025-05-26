package com.catalog_maker.categories.application.commands

data class ListCategoriesRootCommand(
    val pageNo: Int,
    val pageSize: Int
)
