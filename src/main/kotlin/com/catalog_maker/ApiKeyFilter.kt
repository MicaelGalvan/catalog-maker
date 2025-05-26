package com.catalog_maker

import jakarta.servlet.FilterChain
import jakarta.servlet.ServletException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.io.IOException


@Component
class ApiKeyFilter : OncePerRequestFilter() {
    @Value("\${api.key}")
    private val apiKey: String? = null

    @Throws(ServletException::class, IOException::class)
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val key = request.getHeader("X-API-KEY")

        if (apiKey != key) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)
            response.getWriter().write("Invalid API Key")
            return
        }

        filterChain.doFilter(request, response)
    }
}
