package clinica.med.api.controller;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.Endereco;
import clinica.med.api.model.dto.request.DadosAtualizacaoMedico;
import clinica.med.api.model.dto.request.DadosCadastroMedico;
import clinica.med.api.model.dto.request.DadosEndereco;
import clinica.med.api.model.dto.request.DadosListagemMedico;
import clinica.med.api.model.dto.response.DadosDetalhamentoMedico;
import clinica.med.api.model.enums.Especialidade;
import clinica.med.api.service.MedicoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@AutoConfigureJsonTesters
public class MedicoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JacksonTester<DadosCadastroMedico> dadosCadastroMedicoJson;

    @Autowired
    private JacksonTester<DadosAtualizacaoMedico> dadosAtualizacaoMedicoJson;

    @Autowired
    private JacksonTester<DadosDetalhamentoMedico> dadosDetalhamentoMedicoJson;

    @MockitoBean
    private MedicoService service;

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando informacoes estao invalidas")
    @WithMockUser
    void cadastrarCenario1() throws Exception {
        var response = mvc
                .perform(post("/medicos"))
                .andReturn().getResponse();

        assertThat(response.getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 201 quando informacoes estao validas")
    @WithMockUser
    void cadastrarCenario2() throws Exception {
        var dadosCadastro = new DadosCadastroMedico(
                "Medico",
                "medico@voll.med",
                "61999999999",
                "123456",
                Especialidade.CARDIOLOGIA,
                dadosEndereco());

        var dadosDetalhamento = new DadosDetalhamentoMedico(
                1L,
                dadosCadastro.nome(),
                dadosCadastro.email(),
                dadosCadastro.crm(),
                dadosCadastro.telefone(),
                dadosCadastro.especialidade(),
                new Endereco(dadosCadastro.endereco())
        );

        when(service.cadastrar(any(DadosCadastroMedico.class))).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(post("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroMedicoJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        var jsonEsperado = dadosDetalhamentoMedicoJson.write(dadosDetalhamento).getJson();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED.value());
        assertThat(response.getContentAsString()).isEqualTo(jsonEsperado);
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando nome é nulo")
    @WithMockUser
    void cadastrarCenario3() throws Exception {
        var dadosCadastro = new DadosCadastroMedico(
                null,
                "medico@voll.med",
                "61999999999",
                "123456",
                Especialidade.CARDIOLOGIA,
                dadosEndereco());

        var response = mvc
                .perform(post("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroMedicoJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando email é inválido")
    @WithMockUser
    void cadastrarCenario4() throws Exception {
        var dadosCadastro = new DadosCadastroMedico(
                "Medico",
                "email-invalido",
                "61999999999",
                "123456",
                Especialidade.CARDIOLOGIA,
                dadosEndereco());

        var response = mvc
                .perform(post("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroMedicoJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando CRM é inválido")
    @WithMockUser
    void cadastrarCenario5() throws Exception {
        var dadosCadastro = new DadosCadastroMedico(
                "Medico",
                "medico@voll.med",
                "61999999999",
                "123",
                Especialidade.CARDIOLOGIA,
                dadosEndereco());

        var response = mvc
                .perform(post("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroMedicoJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando listar médicos")
    @WithMockUser
    void listarCenario1() throws Exception {
        Page<DadosListagemMedico> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        var response = mvc
                .perform(get("/medicos"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando atualizar médico com dados válidos")
    @WithMockUser
    void atualizarCenario1() throws Exception {
        var dadosAtualizacao = new DadosAtualizacaoMedico(
                1L,
                "Medico Atualizado",
                "61988888888",
                dadosEndereco());

        var dadosDetalhamento = new DadosDetalhamentoMedico(
                1L,
                dadosAtualizacao.nome(),
                "medico@voll.med",
                "123456",
                dadosAtualizacao.telefone(),
                Especialidade.CARDIOLOGIA,
                new Endereco(dadosEndereco())
        );

        when(service.atualizar(any(DadosAtualizacaoMedico.class))).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(put("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosAtualizacaoMedicoJson.write(dadosAtualizacao).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando atualizar com id nulo")
    @WithMockUser
    void atualizarCenario2() throws Exception {
        var dadosAtualizacao = new DadosAtualizacaoMedico(
                null,
                "Medico Atualizado",
                "61988888888",
                dadosEndereco());

        var response = mvc
                .perform(put("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosAtualizacaoMedicoJson.write(dadosAtualizacao).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 204 quando excluir médico com sucesso")
    @WithMockUser(roles = "ADMIN")
    void excluirCenario1() throws Exception {
        doNothing().when(service).excluir(1L);

        var response = mvc
                .perform(delete("/medicos/1"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando excluir médico inexistente")
    @WithMockUser(roles = "ADMIN")
    void excluirCenario2() throws Exception {
        doThrow(new ValidacaoException("Médico não encontrado!"))
                .when(service).excluir(999L);

        var response = mvc
                .perform(delete("/medicos/999"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando detalhar médico existente")
    @WithMockUser
    void detalharCenario1() throws Exception {
        var dadosDetalhamento = new DadosDetalhamentoMedico(
                1L,
                "Medico",
                "medico@voll.med",
                "123456",
                "61999999999",
                Especialidade.CARDIOLOGIA,
                new Endereco(dadosEndereco())
        );

        when(service.detalhar(1L)).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(get("/medicos/1"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando detalhar médico inexistente")
    @WithMockUser
    void detalharCenario2() throws Exception {
        when(service.detalhar(999L)).thenThrow(new ValidacaoException("Médico não encontrado!"));

        var response = mvc
                .perform(get("/medicos/999"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    private DadosEndereco dadosEndereco() {
        return new DadosEndereco(
                "rua xpto",
                "bairro",
                "00000000",
                "Brasilia",
                "DF",
                null,
                null
        );
    }
}