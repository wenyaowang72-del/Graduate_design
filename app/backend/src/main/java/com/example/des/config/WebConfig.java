package com.example.des.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration class for setting up CORS mappings to allow cross-origin requests.
 *
 * <p>This class temporarily enables CORS for the application, allowing requests from
 * specific domains to interact with the backend. In the future, custom filters may
 * be added to provide more fine-grained control over the request handling process.</p>
 *
 * <p>
 * This configuration allows:
 * <ul>
 *   <li>Requests from the domain "http://localhost:5173"</li>
 *   <li>Credentials (e.g., cookies) to be included in cross-origin requests</li>
 *   <li>Allowed HTTP methods: GET, POST, PUT, DELETE, OPTIONS</li>
 *   <li>All request headers</li>
 *   <li>Maximum age for the CORS request preflight cache: 3600 seconds</li>
 * </ul>
 * </p>
 *
 * @author Yuxing
 */
@Configuration
public class WebConfig implements WebMvcConfigurer{
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // path
        registry.addMapping("/**")
                // domain
//                .allowedOrigins("http://localhost:5173")
//                .allowedOrigins("*")
                .allowedOriginPatterns("*")
                // cookie
                .allowCredentials(true)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // request head
                .allowedHeaders("*")
                // time
                .maxAge(3600);
    }
}
