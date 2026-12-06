package esprit.canditature;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI candidatureOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API Candidature")
                .description("Microservice candidature : permet à un candidat de postuler à une offre. "
                        + "Appelle CANDIDAT et JOB via OpenFeign (découverte par Eureka).")
                .version("1.0"));
    }
}