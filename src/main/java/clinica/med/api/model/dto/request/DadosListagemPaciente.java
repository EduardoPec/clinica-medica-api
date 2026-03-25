package clinica.med.api.model.dto.request;

import clinica.med.api.model.Paciente;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DTO Listagem de Paciente", description = "DTO para listagem de paciente")
public record DadosListagemPaciente(Long id, String nome, String email, String cpf) {

    public DadosListagemPaciente(Paciente paciente) {
        this(paciente.getId(), paciente.getNome(), paciente.getEmail(), paciente.getCpf());
    }
}
