package mz.txapita.ride.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração para servir ficheiros estáticos enviados (upload).
 * Os uploads ficam acessíveis em /uploads/** e apontam para a pasta configurada.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.uploads.pasta}")
    private String pastaUploads;

    @Value("${app.uploads.url-publica}")
    private String urlPublica;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(urlPublica + "/**")
                .addResourceLocations("file:" + pastaUploads + "/");
    }
}
