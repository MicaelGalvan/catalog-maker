package com.catalog_maker.products.infrastructure.services

import com.catalog_maker.products.domain.contracts.ImageStorageService
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile


@Service
class SpringCloudinaryStorageService(
    private val cloudinary: Cloudinary
) : ImageStorageService {

    override fun store(file: MultipartFile, productId: Long): String {
        // Creamos un folder por producto para orden
        val folder = "products/$productId"
        // Opciones: carpeta, uso de identificador aleatorio, formato original
        val uploadOptions = ObjectUtils.asMap(
            "folder", folder,
            "use_filename", true,
            "unique_filename", false,
            "overwrite", false
        )
        val result = cloudinary.uploader().upload(file.bytes, uploadOptions)
        // Devuelve la URL segura (https)
        return result["secure_url"] as String
    }
}
