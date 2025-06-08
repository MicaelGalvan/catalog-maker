package com.catalog_maker.products.application.handlers

import com.catalog_maker.products.application.commands.CreateProductCommand
import com.catalog_maker.products.domain.contracts.ImageStorageService
import com.catalog_maker.products.domain.contracts.ProductRepository
import com.catalog_maker.products.domain.models.Image
import com.catalog_maker.products.domain.models.Product
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CreateProductHandler(
    private val productRepo: ProductRepository,
    private val imageStorage: ImageStorageService  // inyectará tu CloudinaryService
) {
    @Transactional
    fun handle(command: CreateProductCommand): Product {
        val product = Product(name = command.name, description = command.description)
        val saved = productRepo.save(product)

        command.images.forEach { file ->
            val url = imageStorage.store(file, saved.id!!)
            saved.addImage(Image(url = url))
        }
        return productRepo.save(saved)
    }
}
