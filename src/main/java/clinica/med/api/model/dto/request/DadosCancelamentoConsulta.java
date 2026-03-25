package clinica.med.api.model.dto.request;

import clinica.med.api.model.enums.MotivoCancelamento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "DTO Cancelamento de Consulta", description = "DTO para cancelamento de consulta")
public record DadosCancelamentoConsulta(
        @NotNull
        Long idConsulta,
        @NotNull
        MotivoCancelamento motivo) {
}
