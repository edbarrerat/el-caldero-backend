package cl.elcaldero.el_caldero_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/error").permitAll()
                // Reglas de tu compañero para Productos
                .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/productos").denyAll()
                .requestMatchers(HttpMethod.PUT, "/api/productos/*").denyAll()
                .requestMatchers(HttpMethod.DELETE, "/api/productos/*").denyAll()
                // Tus 8 endpoints con /api/v1/ habilitados para pruebas CRUD
                .requestMatchers(
                    "/api/v1/regiones/**",
                    "/api/v1/comunas/**",
                    "/api/v1/direcciones/**",
                    "/api/v1/juegos/**",
                    "/api/v1/expansiones/**",
                    "/api/v1/marcas/**",
                    "/api/v1/tipos/**",
                    "/api/v1/imagenes/**"
                ).permitAll()
                .anyRequest().denyAll()
            )
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }
}