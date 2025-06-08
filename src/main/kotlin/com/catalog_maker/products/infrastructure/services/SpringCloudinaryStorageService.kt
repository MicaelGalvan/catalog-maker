package com.catalog_maker.products.infrastructure.services

import com.catalog_maker.products.domain.contracts.ImageStorageService
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.UUID


@Service
class SpringCloudinaryStorageService(
    private val cloudinary: Cloudinary
) : ImageStorageService {

    override fun store(file: MultipartFile, productId: Long): String {
        val folder = "products/$productId"
        val uniqueFilename = UUID.randomUUID().toString()

        val uploadOptions = ObjectUtils.asMap(
            "folder", folder,
            "public_id", uniqueFilename,
            "overwrite", false
        )

        val result = cloudinary.uploader().upload(file.bytes, uploadOptions)
        return result["secure_url"] as String
    }
}
