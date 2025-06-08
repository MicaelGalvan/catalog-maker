package com.catalog_maker.products.application.handlers

import com.catalog_maker.products.application.commands.UpdateProductCommand
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Product
import org.springframework.stereotype.Service

@Service
class UpdateProductHandler(
    private val productRepo: ProductRepository
) {
    fun handle(command: UpdateProductCommand): Product {
        val product = productRepo.findById(command.id)
        if (product == null) {
            throw IllegalArgumentException("Product not found")
        }

        product.name = command.name
        product.description = command.description


        val productToSave = Product(
            id = product.id,
            name = product.name,
            description = product.description
        )
        return productRepo.save(productToSave)
    }
}
