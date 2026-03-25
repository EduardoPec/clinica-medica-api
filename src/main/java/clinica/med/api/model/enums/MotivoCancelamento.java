package clinica.med.api.model.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Motivos de cancelamento disponíveis")
public enum MotivoCancelamento {
    PACIENTE_DESISTIU,
    MEDICO_CANCELOU,
    OUTROS;
}
