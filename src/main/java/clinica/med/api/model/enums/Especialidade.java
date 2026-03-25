package clinica.med.api.model.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Especialidades médicas disponíveis")
public enum Especialidade {
    ORTOPEDIA,
    CARDIOLOGIA,
    GINECOLOGIA,
    DERMATOLOGIA
}
