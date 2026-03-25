package clinica.med.api.model.dto.response;

import clinica.med.api.model.Endereco;
import clinica.med.api.model.Paciente;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DTO Detalhes do Paciente", description = "DTO com detalhes do paciente")
public record DadosDetalhamentoPaciente(Long id, String nome, String email, String telefone, String cpf, Endereco endereco) {

    public DadosDetalhamentoPaciente(Paciente paciente) {
        this(paciente.getId(), paciente.getNome(), paciente.getEmail(), paciente.getTelefone(), paciente.getCpf(), paciente.getEndereco());
    }
}
