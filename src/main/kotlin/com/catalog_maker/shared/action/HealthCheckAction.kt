package com.catalog_maker.shared.action

import org.springframework.http.ResponseEntity
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.CrossOrigin

@CrossOrigin(origins = ["https://v0-frontend-for-backend-replacemen.vercel.app"])
@RestController
@RequestMapping("/api/check/server")
class HealthCheckAction {

    @GetMapping("/alive")
    @Transactional(readOnly = true)
    fun assignCategory(): ResponseEntity<String> {
        return ResponseEntity.ok("alive")
    }
}