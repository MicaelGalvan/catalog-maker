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
            ?: throw IllegalArgumentException("Product not found")

        val convertedImages: MutableList<Image> = product.images
            .map { Image(id = it.id, url = it.url) }
            .toMutableList()

        val productToUpdate = Product(
            id = product.id,
            name = command.name,
            description = command.description ?: "",
            images = convertedImages
        )
        productToUpdate.name = command.name
        productToUpdate.description = command.description ?: ""

        // Eliminar imágenes existentes (opcional según lógica de negocio)
        productToUpdate.images?.clear()

        // Subir nuevas imágenes
        command.images.forEach { file ->
            val url = imageStorage.store(file, product.id!!)
            productToUpdate.addImage(Image(url = url))
        }

        return productRepo.save(productToUpdate)
    }
}
