package com.catalog_maker.products.application.handlers

import com.catalog_maker.products.domain.contracts.ProductRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeleteProductHandler(
    private val productRepo: ProductRepository,
) {
    @Transactional
    fun handle(id: Long) {
       productRepo.deleteById(id)
    }
}
