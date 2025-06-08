package com.catalog_maker.products.application.handlers

import com.catalog_maker.products.application.commands.UpdateProductCommand
import com.catalog_maker.products.domain.contracts.ImageStorageService
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Image
import com.catalog_maker.products.domain.models.Product
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UpdateProductHandler(
    private val productRepo: ProductRepository,
    private val imageStorage: ImageStorageService
) {
    @Transactional
    fun handle(command: UpdateProductCommand): Product {
        val product = productRepo.findById(command.id)
        if (product == null) {
            throw IllegalArgumentException("Product not found")
        }

        product.name = command.name
        product.description = command.description

        // Eliminar imágenes anteriores
        product.images?.clear()

        // Guardar imágenes nuevas si hay
        command.images.forEach { file ->
            val url = imageStorage.store(file, product.id!!)
            product.addImage(Image(url = url))
        }

        return productRepo.save(product)
    }
}
