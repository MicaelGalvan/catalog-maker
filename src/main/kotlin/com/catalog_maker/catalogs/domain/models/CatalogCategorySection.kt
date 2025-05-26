package com.catalog_maker.catalogs.domain.models

data class CatalogCategorySection(
    val categoryName: String,
    val order: Int,
    val products: List<CatalogProduct>
)
