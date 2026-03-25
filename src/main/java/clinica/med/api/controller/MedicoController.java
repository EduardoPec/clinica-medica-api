package clinica.med.api.controller;

import clinica.med.api.model.dto.request.DadosAtualizacaoMedico;
import clinica.med.api.model.dto.request.DadosCadastroMedico;
import clinica.med.api.model.dto.response.DadosDetalhamentoMedico;
import clinica.med.api.model.dto.request.DadosListagemMedico;
import clinica.med.api.service.MedicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/medicos")
@SecurityRequirement(name = "bearer-key")
@Tag(name = "Médicos", description = "Endpoints para gerenciamento de médicos")
public class MedicoController {

    @Autowired
    private MedicoService service;

    @PostMapping
    @Operation(summary = "Cadastrar um novo médico", description ="Cadastra um médico no sistema. O CRM deve ser único")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Médico cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou CRM já cadastrado"),
            @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<DadosDetalhamentoMedico> cadastrar (@RequestBody @Valid DadosCadastroMedico dados) {
        var medico = service.cadastrar(dados);

        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(medico.id())
                .toUri();

        return ResponseEntity.created(uri).body(medico);
    }

    @GetMapping
    @Operation(summary = "Listar médicos ativos", description ="Retorna uma lista paginada de médicos ativos no sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<Page<DadosListagemMedico>> listar (@PageableDefault(size = 10, sort = {"nome"}) Pageable paginacao) {
        var page = service.listar(paginacao);
        return ResponseEntity.ok(page);
    }

    @PutMapping
    @Operation(summary = "Atualizar dados de um médico", description ="Atualiza as informações de um médico existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Médico atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    public ResponseEntity atualizar (@RequestBody @Valid DadosAtualizacaoMedico dados) {
        var medico = service.atualizar(dados);
        return ResponseEntity.ok(medico);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir um médico", description ="Realiza exclusão lógica do médico (inativação)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Médico excluído com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado. Requer role ADMIN"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    public ResponseEntity excluir (@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar um médico específico", description ="Retorna todos os dados de um médico pelo ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Médico encontrado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autorizado"),
            @ApiResponse(responseCode = "404", description = "Médico não encontrado")
    })
    public ResponseEntity detalhar (@PathVariable Long id) {
        var medico = service.detalhar(id);
        return ResponseEntity.ok(medico);
    }
}
