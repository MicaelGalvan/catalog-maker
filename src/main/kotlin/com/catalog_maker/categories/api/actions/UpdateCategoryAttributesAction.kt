package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.application.handlers.UpdateCategoryAttributesHandler
import com.catalog_maker.categories.application.commands.UpdateCategoryAttributesCommand
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/categories")
class UpdateCategoryAttributesAction @Autowired constructor(
    private val updateAttributesHandler: UpdateCategoryAttributesHandler
) {
    @PutMapping("/{categoryId}/attributes")
    fun execute(
        @PathVariable categoryId: String,
        @RequestBody attributes: Map<String, String>
    ): ResponseEntity<Unit> {

        val command = UpdateCategoryAttributesCommand(
            categoryId = categoryId,
            attributes = attributes
        )
        updateAttributesHandler.handle(command)
        return ResponseEntity.ok().build()
    }
}
