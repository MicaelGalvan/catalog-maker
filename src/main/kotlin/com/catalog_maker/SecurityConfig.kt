import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors()  // Habilita el soporte CORS basado en WebConfig.kt
            .and()
            .csrf().disable() // Opcional: desactiva CSRF para APIs públicas
            .authorizeHttpRequests {
                it.anyRequest().permitAll() // Permite todas las rutas sin autenticación
            }

        return http.build()
    }
}
