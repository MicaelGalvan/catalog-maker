package com.catalog_maker.products.api.actions

import com.catalog_maker.products.application.handlers.DeleteProductHandler
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/products")
class DeleteProductAction(
    val deleteHandler: DeleteProductHandler,
) {

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: Long
    ): ResponseEntity<String> {
        deleteHandler.handle(id)
        return ResponseEntity.ok("Deleted")
    }

}
