package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.api.dtos.UpdateCategoryRequest
import com.catalog_maker.categories.application.handlers.UpdateCategoryHandler
import com.catalog_maker.categories.application.commands.UpdateCategoryCommand
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/categories")
class UpdateCategoryAction @Autowired constructor(
    private val updateCategoryHandler: UpdateCategoryHandler
) {
    @PutMapping("/{categoryId}")
    fun execute(
        @PathVariable categoryId: String,
        @RequestBody request: UpdateCategoryRequest
    ): ResponseEntity<Unit> {
        val command = UpdateCategoryCommand(categoryId, request.order,request.name)

        updateCategoryHandler.handle(command)
        return ResponseEntity.ok().build()
    }
}

