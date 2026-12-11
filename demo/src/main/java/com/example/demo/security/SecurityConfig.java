
package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(
                    (request, response, exception) ->
                        response.sendError(
                            HttpStatus.UNAUTHORIZED.value(),
                            "Autenticação necessária."
                        )
                )
                .accessDeniedHandler(
                    (request, response, exception) ->
                        response.sendError(
                            HttpStatus.FORBIDDEN.value(),
                            "Acesso negado."
                        )
                )
            )

            .authorizeHttpRequests(authorize -> authorize

                // ===== ROTAS PÚBLICAS =====

                .requestMatchers(
                    "/error",
                    "/public/register",
                    "/public/login"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/imoveis",
                    "/imoveis/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/fotos/imovel/*",
                    "/fotos/*/arquivo"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/imoveis/sabermais/**"
                ).permitAll()

                // ===== OFERTAS =====

                .requestMatchers(
                    HttpMethod.POST,
                    "/ofertas"
                ).hasRole("USER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/ofertas/minhas"
                ).hasRole("USER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/ofertas/pendentes",
                    "/ofertas/aceitas"
                ).hasRole("CORRETOR")

                .requestMatchers(
                    HttpMethod.GET,
                    "/ofertas/admin"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/ofertas/*/aceitar",
                    "/ofertas/*/recusar"
                ).hasRole("CORRETOR")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/ofertas/admin/**"
                ).hasRole("ADMIN")

                // ===== CONTRATOS =====

                .requestMatchers(
                    HttpMethod.POST,
                    "/contratos"
                ).hasRole("CORRETOR")

                .requestMatchers(
                    HttpMethod.GET,
                    "/contratos/corretor"
                ).hasRole("CORRETOR")

                .requestMatchers(
                    HttpMethod.GET,
                    "/contratos/admin"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/contratos/*/pdf"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/contratos/meus"
                ).hasRole("USER")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/contratos/*/aprovar",
                    "/contratos/*/rejeitar",
                    "/contratos/*/cancelar"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/contratos/*/assinar"
                ).hasRole("USER")

                // ===== FAVORITOS =====

                // Cliente consulta seus favoritos
                .requestMatchers(
                    HttpMethod.GET,
                    "/favoritos"
                ).hasRole("USER")

                // Cliente adiciona um imóvel aos favoritos
                .requestMatchers(
                    HttpMethod.POST,
                    "/favoritos/*"
                ).hasRole("USER")

                // Cliente remove um imóvel dos favoritos
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/favoritos/*"
                ).hasRole("USER")

                // ===== STATUS DOS IMÓVEIS =====

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/imoveis/*/status"
                ).hasAnyRole("ADMIN", "CORRETOR")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/imoveis/*/status"
                ).hasAnyRole("ADMIN", "CORRETOR")

                // ===== ADMINISTRADOR =====

                .requestMatchers(
                    "/users/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/imoveis/**",
                    "/bairros/**",
                    "/tipos_imoveis/**",
                    "/fotos/**"
                ).hasAnyRole("ADMIN", "CORRETOR")

                .requestMatchers(
                    "/email/**"
                ).hasRole("ADMIN")

                // ===== BLOQUEIO PADRÃO =====

                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
