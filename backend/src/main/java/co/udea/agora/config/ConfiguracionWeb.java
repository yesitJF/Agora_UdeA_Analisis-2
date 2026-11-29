package co.udea.agora.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import co.udea.agora.security.AutenticacionInterceptor;

@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private final String[] origenesPermitidos;
    private final String urlFrontend;
    private final AutenticacionInterceptor autenticacionInterceptor;

    public ConfiguracionWeb(
            @Value("${app.cors-origins:http://localhost:5173}") String origenes,
            @Value("${app.frontend-url}") String urlFrontend,
            AutenticacionInterceptor autenticacionInterceptor) {
        this.urlFrontend = urlFrontend;
        this.origenesPermitidos = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(origen -> !origen.isBlank())
                .toArray(String[]::new);
        this.autenticacionInterceptor = autenticacionInterceptor;
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registro) {
        registro.addRedirectViewController("/", urlFrontend);
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOrigins(origenesPermitidos)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .exposedHeaders("Content-Disposition");
    }

    @Override
    public void addInterceptors(org.springframework.web.servlet.config.annotation.InterceptorRegistry registro) {
        registro.addInterceptor(autenticacionInterceptor).addPathPatterns("/api/**");
    }
}
