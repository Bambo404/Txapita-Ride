package mz.txapita.ride.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;

/**
 * Configuração CORS do Txapita Ride.
 * As origens são definidas por app.cors.allowed-origins.
 */
@Configuration
public class CorsConfig {

    @Bean
    public FilterRegistrationBean<CorsOriginFilter> corsFilterRegistration(
            CorsOriginFilter corsOriginFilter) {
        FilterRegistrationBean<CorsOriginFilter> registration =
                new FilterRegistrationBean<>(corsOriginFilter);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
