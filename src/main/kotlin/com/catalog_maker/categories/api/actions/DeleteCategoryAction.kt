package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.api.dtos.DeleteCategoryRequest
import com.catalog_maker.categories.application.handlers.DeleteCategoryHandler
import com.catalog_maker.categories.application.commands.DeleteCategoryCommand
import kotlinx.coroutines.runBlocking
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/categories")
class DeleteCategoryAction(
    private val deleteCategoryHandler: DeleteCategoryHandler,
) {
    @DeleteMapping
    fun execute(@RequestBody request: DeleteCategoryRequest): ResponseEntity<Unit> = runBlocking {
        val command = DeleteCategoryCommand(request.categoryId)
        deleteCategoryHandler.handle(command)
        return@runBlocking ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }
}