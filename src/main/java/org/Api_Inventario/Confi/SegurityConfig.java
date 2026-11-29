
package org.Api_Inventario.Confi;

import org.Api_Inventario.Seguridad.Configuracion.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SegurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private AuthenticationProvider authProvider;

    // Orígenes permitidos para consumir la API
    @Value("${app.cors.allowed-origins:http://localhost:4200,http://localhost:3000,https://localhost:7287,http://localhost:5038}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity) throws Exception {

        return httpSecurity

                // Configuración CORS
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                // API REST sin sesiones CSRF
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        // Solicitudes preflight CORS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Documentación
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml",
                                "/error"
                        ).permitAll()

                        // Autenticación pública
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/registro"
                        ).permitAll()

                        // Consulta pública de productos y categorías
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/categorias",
                                "/api/categorias/**",
                                "/api/productos",
                                "/api/productos/**"
                        ).permitAll()

                        // Administración de categorías
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/categorias",
                                "/api/categorias/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/categorias",
                                "/api/categorias/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/categorias",
                                "/api/categorias/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/categorias",
                                "/api/categorias/**"
                        ).hasRole("ADMINISTRADOR")

                        // Administración de productos
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/productos",
                                "/api/productos/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/productos",
                                "/api/productos/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/productos",
                                "/api/productos/**"
                        ).hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/productos",
                                "/api/productos/**"
                        ).hasRole("ADMINISTRADOR")

                        // Inventario y movimientos
                        .requestMatchers(
                                "/api/inventario",
                                "/api/inventario/**",
                                "/api/movimientos-inventario",
                                "/api/movimientos-inventario/**"
                        ).hasRole("ADMINISTRADOR")

                        // Clientes y proveedores
                        .requestMatchers(
                                "/api/clientes",
                                "/api/clientes/**",
                                "/api/proveedores",
                                "/api/proveedores/**"
                        ).hasRole("ADMINISTRADOR")

                        // Usuarios, roles y permisos
                        .requestMatchers(
                                "/api/usuarios",
                                "/api/usuarios/**",
                                "/api/permisos",
                                "/api/permisos/**",
                                "/api/roles",
                                "/api/roles/**"
                        ).hasRole("ADMINISTRADOR")

                        // Administración de departamentos
                        .requestMatchers(
                                "/api/departamentos",
                                "/api/departamentos/**"
                        ).hasRole("ADMINISTRADOR")

                        // Administración de empleados
                        .requestMatchers(
                                "/api/empleados",
                                "/api/empleados/**"
                        ).hasRole("ADMINISTRADOR")

                        // Administración de descuentos
                        .requestMatchers(
                                "/api/descuentos",
                                "/api/descuentos/**"
                        ).hasRole("ADMINISTRADOR")

                                // Documentos: autorización granular
                        .requestMatchers(
                                "/api/documentos",
                                "/api/documentos/**"
                        ).authenticated()

                        // Denegación por defecto
                        .anyRequest().denyAll()
                )

                // API sin estado
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(authProvider)

                // Filtro JWT
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }

    // Configuración CORS
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Leer orígenes permitidos
        List<String> origenes = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origen -> !origen.isBlank())
                .toList();

        configuration.setAllowedOrigins(origenes);

        // Métodos HTTP permitidos
        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        // Encabezados permitidos
        configuration.setAllowedHeaders(
                Arrays.asList(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        // No utilizamos cookies de autenticación
        // La autenticación se realiza mediante JWT
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}