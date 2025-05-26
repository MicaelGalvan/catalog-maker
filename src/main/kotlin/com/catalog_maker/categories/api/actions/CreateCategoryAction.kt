package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.api.dtos.CreateCategoryRequest
import com.catalog_maker.categories.application.handlers.CreateCategoryHandler
import com.catalog_maker.categories.application.commands.CreateCategoryCommand
import kotlinx.coroutines.runBlocking
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/categories")
class CreateCategoryAction(
    private val createCategoryHandler: CreateCategoryHandler,
) {
    @PostMapping
    fun execute(@RequestBody request: CreateCategoryRequest): ResponseEntity<Unit> = runBlocking {
        val command = CreateCategoryCommand(request.name,request.order, request.parentId)

        createCategoryHandler.handle(command)
        return@runBlocking ResponseEntity.status(HttpStatus.CREATED).build()
    }
}
