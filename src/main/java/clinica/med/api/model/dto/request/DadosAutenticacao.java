package clinica.med.api.model.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "DTO Autenticação", description = "DTO com informações para autenticação")
public record DadosAutenticacao(
        @NotBlank
        String login,
        @NotBlank
        String senha) {
}
