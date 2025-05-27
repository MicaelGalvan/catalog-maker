package com.catalog_maker.products.api.actions


import com.catalog_maker.products.api.dtos.ListProductDto
import com.catalog_maker.products.infrastructure.services.ProductCategoryService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class ProductSearchAction(
    private val productCategoryService: ProductCategoryService
) {

    @GetMapping("/search")
    @Transactional(readOnly = true)
    fun findProductsByName(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int,
        @RequestParam name: String
    ): Page<ListProductDto> {
        val pageable = PageRequest.of(page, size)

        return productCategoryService.findProductsByName(name,pageable)
    }
}