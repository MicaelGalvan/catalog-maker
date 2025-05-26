package com.catalog_maker.catalogs.domain.contracts

import com.catalog_maker.catalogs.domain.models.CatalogCategorySection
import com.catalog_maker.catalogs.domain.models.CatalogProduct
import java.io.ByteArrayOutputStream

interface CatalogService {
    fun generatePdf(products: List<CatalogCategorySection>): ByteArrayOutputStream
}