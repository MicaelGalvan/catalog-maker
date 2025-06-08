package com.catalog_maker.products.application.handlers

import com.catalog_maker.products.domain.contracts.ProductRepository
import org.springframework.stereotype.Service

@Service
class DeleteProductHandler(
    private val productRepo: ProductRepository,
) {
    fun handle(id: Long) {
       productRepo.deleteById(id)
    }
}
