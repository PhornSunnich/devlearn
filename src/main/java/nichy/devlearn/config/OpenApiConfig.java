package nichy.devlearn.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI devLearnOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DevLearn SIS API")
                        .version("1.0.0")
                        .description("REST API documentation for DevLearn Student Information System"));
    }
}