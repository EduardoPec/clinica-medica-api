package clinica.med.api.controller;

import clinica.med.api.model.dto.request.DadosAgendamentoConsulta;
import clinica.med.api.model.dto.request.DadosCancelamentoConsulta;
import clinica.med.api.service.ConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/consultas")
@SecurityRequirement(name = "bearer-key")
@Tag(name = "Consultas", description = "Endpoints para gerenciamento de consultas médicas")
public class ConsultaController {

    @Autowired
    private ConsultaService service;

    @PostMapping
    @Operation(summary = "Agendar uma nova consulta", description = """
                    Agendamento de consulta médica com validações de regras de negócio:
                    - A consulta deve ser agendada com pelo menos 30 minutos de antecedência
                    - A consulta deve estar dentro do horário de funcionamento (07:00 às 18:00, exceto domingo)
                    - O médico e paciente devem estar ativos
                    - O médico não pode ter outra consulta no mesmo horário
                    - O paciente não pode ter mais de uma consulta por dia
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Consulta agendada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida ou violação de regra de negócio"),
            @ApiResponse(responseCode = "401", description = "Não autorizado. Token JWT não fornecido ou inválido"),
            @ApiResponse(responseCode = "403", description = "Acesso negado. Sem permissão para acessar este recurso")
    })
    public ResponseEntity agendar(@RequestBody @Valid DadosAgendamentoConsulta dados) {
        var consulta = service.agendar(dados);
        return ResponseEntity.ok(consulta);
    }

    @DeleteMapping
    @Operation(summary = "Cancelar uma consulta", description = """
                    Cancela uma consulta existente informando o motivo.
                    O cancelamento só pode ser feito com pelo menos 24 horas de antecedência.
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Consulta cancelada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Requisição inválida ou violação de regra de negócio"),
            @ApiResponse(responseCode = "401", description = "Não autorizado. Token JWT não fornecido ou inválido"),
            @ApiResponse(responseCode = "404", description = "Consulta não encontrada")
    })
    public ResponseEntity cancelar(@RequestBody @Valid DadosCancelamentoConsulta dados) {
        service.cancelar(dados);
        return ResponseEntity.noContent().build();
    }
}
