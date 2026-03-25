package clinica.med.api.controller;

import clinica.med.api.model.dto.request.DadosAgendamentoConsulta;
import clinica.med.api.model.dto.request.DadosCancelamentoConsulta;
import clinica.med.api.model.dto.response.DadosDetalhamentoConsulta;
import clinica.med.api.model.enums.Especialidade;
import clinica.med.api.model.enums.MotivoCancelamento;
import clinica.med.api.service.ConsultaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJsonTesters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@AutoConfigureJsonTesters
public class ConsultaControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JacksonTester<DadosAgendamentoConsulta> dadosAgendamentoConsultaJson;

    @Autowired
    private JacksonTester<DadosCancelamentoConsulta> dadosCancelamentoConsultaJson;

    @Autowired
    private JacksonTester<DadosDetalhamentoConsulta> dadosDetalhamentoConsultaJson;

    @MockitoBean
    private ConsultaService service;

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando informações estão inválidas")
    @WithMockUser
    void agendarCenario1() throws Exception {
        var response = mvc.perform(post("/consultas"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando informações estão válidas")
    @WithMockUser
    void agendarCenario2() throws Exception {
        var data = LocalDateTime.now().plusHours(1);
        var especialidade = Especialidade.CARDIOLOGIA;

        var dadosDetalhamento = new DadosDetalhamentoConsulta(null, 2l, 5l, data, null);
        when(service.agendar(any())).thenReturn(dadosDetalhamento);

        var response = mvc.perform(
                post("/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dadosAgendamentoConsultaJson.write(
                                new DadosAgendamentoConsulta(2l, 5l, data, especialidade)
                        ).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());

        var jsonEsperado = dadosDetalhamentoConsultaJson.write(dadosDetalhamento).getJson();

        assertThat(response.getContentAsString()).isEqualTo(jsonEsperado);
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando idPaciente é nulo")
    @WithMockUser
    void agendarCenario3() throws Exception {
        var data = LocalDateTime.now().plusHours(1);
        var dadosAgendamento = new DadosAgendamentoConsulta(1L, null, data, Especialidade.CARDIOLOGIA);

        var response = mvc.perform(
                        post("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosAgendamentoConsultaJson.write(dadosAgendamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando data é nula")
    @WithMockUser
    void agendarCenario4() throws Exception {
        var dadosAgendamento = new DadosAgendamentoConsulta(1L, 1L, null, Especialidade.CARDIOLOGIA);

        var response = mvc.perform(
                        post("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosAgendamentoConsultaJson.write(dadosAgendamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando data é no passado")
    @WithMockUser
    void agendarCenario5() throws Exception {
        var data = LocalDateTime.now().minusHours(1);
        var dadosAgendamento = new DadosAgendamentoConsulta(1L, 1L, data, Especialidade.CARDIOLOGIA);

        var response = mvc.perform(
                        post("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosAgendamentoConsultaJson.write(dadosAgendamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 200 quando idMedico é nulo e especialidade informada")
    @WithMockUser
    void agendarCenario6() throws Exception {
        var data = LocalDateTime.now().plusHours(1);
        var dadosAgendamento = new DadosAgendamentoConsulta(null, 1L, data, Especialidade.CARDIOLOGIA);
        var dadosDetalhamento = new DadosDetalhamentoConsulta(null, 1L, 1L, data, null);

        when(service.agendar(any())).thenReturn(dadosDetalhamento);

        var response = mvc.perform(
                        post("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosAgendamentoConsultaJson.write(dadosAgendamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 204 quando cancelamento é válido")
    @WithMockUser
    void cancelarCenario1() throws Exception {
        var dadosCancelamento = new DadosCancelamentoConsulta(1L, MotivoCancelamento.PACIENTE_DESISTIU);
        doNothing().when(service).cancelar(any());

        var response = mvc.perform(
                        delete("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosCancelamentoConsultaJson.write(dadosCancelamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando idConsulta é nulo")
    @WithMockUser
    void cancelarCenario2() throws Exception {
        var dadosCancelamento = new DadosCancelamentoConsulta(null, MotivoCancelamento.PACIENTE_DESISTIU);

        var response = mvc.perform(
                        delete("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosCancelamentoConsultaJson.write(dadosCancelamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando motivo é nulo")
    @WithMockUser
    void cancelarCenario3() throws Exception {
        var dadosCancelamento = new DadosCancelamentoConsulta(1L, null);

        var response = mvc.perform(
                        delete("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(dadosCancelamentoConsultaJson.write(dadosCancelamento).getJson())
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    @DisplayName("Deveria devolver codigo http 400 quando corpo da requisição está vazio")
    @WithMockUser
    void cancelarCenario4() throws Exception {
        var response = mvc.perform(
                        delete("/consultas")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}
