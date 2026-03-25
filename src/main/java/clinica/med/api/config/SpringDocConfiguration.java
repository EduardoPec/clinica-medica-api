package clinica.med.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Clinica Médica API",
                description = "API para gerenciamento de consultas, médicos e pacientes de uma clínica médica",
                version ="v1",
                contact = @Contact(
                        name = "Eduardo Peçanha",
                        email = "eduardopecanha05@gmail.com",
                        url = "https://github.com/eduardopec"
                )
        )
)
public class SpringDocConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("""
                                                Informe o token JWT obtido no endpoint /login
                                                
                                                Como obter o token:
                                                1. Acesse o endpoint POST /login
                                                2. Informe suas credenciais
                                                3. Copie o token retornado
                                                4. Clique no botão "Authorize" e insira: Bearer {seu-token}
                                                """)));
    }
}
