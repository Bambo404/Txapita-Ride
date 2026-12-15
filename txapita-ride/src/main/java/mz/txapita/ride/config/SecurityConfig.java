package mz.txapita.ride.config;

import jakarta.servlet.DispatcherType;
import mz.txapita.ride.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.disable())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/", "/passageiro.html", "/admin.html", "/chat.html",
                                "/websocket.html", "/ajustar-mapa.html", "/teste-mapa.html",
                                "/passageiro.css", "/passageiro.js", "/admin.css", "/admin.js",
                                "/vendor/**", "/ws/**", "/ws-native/**").permitAll()
                        .requestMatchers("/api/auth/**", "/api/admin/auth/login",
                                "/api/locais/**", "/api/planos", "/api/estimativa",
                                "/api/health", "/api/public/rota/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/corridas/solicitar",
                                "/api/corridas/*/aceitar-contraproposta",
                                "/api/corridas/*/rejeitar-contraproposta",
                                "/api/corridas/*/avaliar-motorista").hasRole("PASSAGEIRO")
                        .requestMatchers(HttpMethod.POST, "/api/corridas/*/aceitar",
                                "/api/corridas/*/contrapropor",
                                "/api/corridas/*/iniciar",
                                "/api/corridas/*/finalizar",
                                "/api/corridas/*/avaliar-passageiro").hasRole("MOTORISTA")
                        .requestMatchers(HttpMethod.POST, "/api/corridas/*/resolver-emergencia")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/corridas/*/cancelar",
                                "/api/corridas/*/panico")
                        .hasAnyRole("PASSAGEIRO", "MOTORISTA")
                        .requestMatchers(HttpMethod.GET, "/api/corridas/*")
                        .hasAnyRole("PASSAGEIRO", "MOTORISTA", "ADMIN")
                        .requestMatchers("/api/corridas/**").authenticated()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/motorista/proximos").hasRole("ADMIN")
                        .requestMatchers("/api/motorista/**", "/api/assinaturas/**")
                        .hasRole("MOTORISTA")
                        .requestMatchers("/api/chat/**").hasRole("MOTORISTA")
                        .requestMatchers(HttpMethod.GET, "/uploads/**").hasAnyRole("MOTORISTA", "ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
