package com.catalog_maker.categories.api.actions

import com.catalog_maker.categories.api.dtos.ChangeCategoryFatherRequest
import com.catalog_maker.categories.application.commands.ChangeCategoryFatherCommand
import com.catalog_maker.categories.application.handlers.ChangeCategoryFatherHandler
import kotlinx.coroutines.runBlocking
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/categories")
class ChangeCategoryFatherAction(
    private val changeCategoryFatherHandler: ChangeCategoryFatherHandler,
) {
    @PostMapping("/change/father")

    fun execute(@RequestBody request: ChangeCategoryFatherRequest): ResponseEntity<Unit> = runBlocking {
        val command = ChangeCategoryFatherCommand(request.categoryId, request.newParentId)
        changeCategoryFatherHandler.handle(command)
        return@runBlocking ResponseEntity.status(HttpStatus.CREATED).build()
    }
}
