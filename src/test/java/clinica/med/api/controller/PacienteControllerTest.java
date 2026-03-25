package clinica.med.api.controller;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.Endereco;
import clinica.med.api.model.dto.request.DadosAtualizacaoPaciente;
import clinica.med.api.model.dto.request.DadosCadastroPaciente;
import clinica.med.api.model.dto.request.DadosEndereco;
import clinica.med.api.model.dto.request.DadosListagemPaciente;
import clinica.med.api.model.dto.response.DadosDetalhamentoPaciente;
import clinica.med.api.service.PacienteService;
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
public class PacienteControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JacksonTester<DadosCadastroPaciente> dadosCadastroPacienteJson;

    @Autowired
    private JacksonTester<DadosAtualizacaoPaciente> dadosAtualizacaoPacienteJson;

    @Autowired
    private JacksonTester<DadosDetalhamentoPaciente> dadosDetalhamentoPacienteJson;

    @MockitoBean
    private PacienteService service;

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando informacoes estao invalidas")
    @WithMockUser
    void cadastrarCenario1() throws Exception {
        var response = mvc
                .perform(post("/pacientes"))
                .andReturn().getResponse();

        assertThat(response.getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 201 quando informacoes estao validas")
    @WithMockUser
    void cadastrarCenario2() throws Exception {
        var dadosCadastro = new DadosCadastroPaciente(
                "Paciente Teste",
                "paciente@email.com",
                "61999999999",
                "52998224725",
                dadosEndereco());

        var dadosDetalhamento = new DadosDetalhamentoPaciente(
                1L,
                dadosCadastro.nome(),
                dadosCadastro.email(),
                dadosCadastro.telefone(),
                dadosCadastro.cpf(),
                new Endereco(dadosCadastro.endereco())
        );

        when(service.cadastrar(any(DadosCadastroPaciente.class))).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroPacienteJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        var jsonEsperado = dadosDetalhamentoPacienteJson.write(dadosDetalhamento).getJson();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED.value());
        assertThat(response.getContentAsString()).isEqualTo(jsonEsperado);
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando nome é nulo")
    @WithMockUser
    void cadastrarCenario3() throws Exception {
        var dadosCadastro = new DadosCadastroPaciente(
                null,
                "paciente@email.com",
                "61999999999",
                "12345678901",
                dadosEndereco());

        var response = mvc
                .perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroPacienteJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando email é inválido")
    @WithMockUser
    void cadastrarCenario4() throws Exception {
        var dadosCadastro = new DadosCadastroPaciente(
                "Paciente Teste",
                "email-invalido",
                "61999999999",
                "12345678901",
                dadosEndereco());

        var response = mvc
                .perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroPacienteJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando CPF é inválido")
    @WithMockUser
    void cadastrarCenario5() throws Exception {
        var dadosCadastro = new DadosCadastroPaciente(
                "Paciente Teste",
                "paciente@email.com",
                "61999999999",
                "123",
                dadosEndereco());

        var response = mvc
                .perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosCadastroPacienteJson.write(dadosCadastro).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando listar pacientes")
    @WithMockUser
    void listarCenario1() throws Exception {
        Page<DadosListagemPaciente> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);

        when(service.listar(any(Pageable.class))).thenReturn(page);

        var response = mvc
                .perform(get("/pacientes"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando atualizar paciente com dados válidos")
    @WithMockUser
    void atualizarCenario1() throws Exception {
        var dadosAtualizacao = new DadosAtualizacaoPaciente(
                1L,
                "Paciente Atualizado",
                "61988888888",
                dadosEndereco());

        var dadosDetalhamento = new DadosDetalhamentoPaciente(
                1L,
                dadosAtualizacao.nome(),
                "paciente@email.com",
                dadosAtualizacao.telefone(),
                "12345678901",
                new Endereco(dadosEndereco())
        );

        when(service.atualizar(any(DadosAtualizacaoPaciente.class))).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(put("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosAtualizacaoPacienteJson.write(dadosAtualizacao).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando atualizar com id nulo")
    @WithMockUser
    void atualizarCenario2() throws Exception {
        var dadosAtualizacao = new DadosAtualizacaoPaciente(
                null,
                "Paciente Atualizado",
                "61988888888",
                dadosEndereco());

        var response = mvc
                .perform(put("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosAtualizacaoPacienteJson.write(dadosAtualizacao).getJson()))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 204 quando excluir paciente com sucesso")
    @WithMockUser(roles = "ADMIN")
    void excluirCenario1() throws Exception {
        doNothing().when(service).excluir(1L);

        var response = mvc
                .perform(delete("/pacientes/1"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando excluir paciente inexistente")
    @WithMockUser(roles = "ADMIN")
    void excluirCenario2() throws Exception {
        doThrow(new ValidacaoException("Paciente não encontrado!"))
                .when(service).excluir(999L);

        var response = mvc
                .perform(delete("/pacientes/999"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando detalhar paciente existente")
    @WithMockUser
    void detalharCenario1() throws Exception {
        var dadosDetalhamento = new DadosDetalhamentoPaciente(
                1L,
                "Paciente Teste",
                "paciente@email.com",
                "61999999999",
                "12345678901",
                new Endereco(dadosEndereco())
        );

        when(service.detalhar(1L)).thenReturn(dadosDetalhamento);

        var response = mvc
                .perform(get("/pacientes/1"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando detalhar paciente inexistente")
    @WithMockUser
    void detalharCenario2() throws Exception {
        when(service.detalhar(999L)).thenThrow(new ValidacaoException("Paciente não encontrado!"));

        var response = mvc
                .perform(get("/pacientes/999"))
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