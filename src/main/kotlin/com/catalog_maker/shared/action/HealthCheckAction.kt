package com.catalog_maker.shared.action

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/healthcheck")
class HealthCheckAction(
) {

    @GetMapping()
    fun assignCategory(): ResponseEntity<String> {
        return ResponseEntity.ok("alive")
    }
}