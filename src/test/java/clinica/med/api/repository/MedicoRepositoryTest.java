package clinica.med.api.repository;

import clinica.med.api.model.Consulta;
import clinica.med.api.model.Medico;
import clinica.med.api.model.Paciente;
import clinica.med.api.model.dto.request.DadosCadastroMedico;
import clinica.med.api.model.dto.request.DadosCadastroPaciente;
import clinica.med.api.model.dto.request.DadosEndereco;
import clinica.med.api.model.enums.Especialidade;
import clinica.med.api.model.enums.MotivoCancelamento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public class MedicoRepositoryTest {

    @Autowired
    private MedicoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deveria devolver null quando unico médico cadastrado não está disponivel na data")
    void escolherMedicoAleatorioLivreNaDataCenario1() {
        var proximaSegundaAs10 = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atTime(10, 0);

        var medico = cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);
        var paciente = cadastrarPaciente("Paciente", "paciente@email.com", "00000000000");
        cadastrarConsulta(medico, paciente, proximaSegundaAs10);

        Page<Medico> medicoLivre = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0,1));

        assertThat(medicoLivre).isEmpty();
    }

    @Test
    @DisplayName("Deveria devolver médico quando ele estiver disponivel na data")
    void escolherMedicoAleatorioLivreNaDataCenario2() {
        var proximaSegundaAs10 = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atTime(10, 0);

        var medico = cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0,1));

        assertThat(medicoPage).isNotEmpty();

        var medicoLivre = medicoPage.getContent().get(0);
        assertThat(medicoLivre).isEqualTo(medico);
    }

    @Test
    @DisplayName("Não deveria devolver médico de outra especialidade")
    void escolherMedicoAleatorioLivreNaDataCenario3() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.CARDIOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isEmpty();
    }

    @Test
    @DisplayName("Não deveria devolver médico inativo mesmo que esteja livre")
    void escolherMedicoAleatorioLivreNaDataCenario4() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        var medico = cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);
        medico.inativar();
        em.persist(medico);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isEmpty();
    }

    @Test
    @DisplayName("Deveria devolver médico quando a consulta no horário estiver cancelada")
    void escolherMedicoAleatorioLivreNaDataCenario5() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        var medico = cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);
        var paciente = cadastrarPaciente("Paciente", "paciente@email.com", "00000000000");

        var consulta = new Consulta(medico, paciente, proximaSegundaAs10);
        consulta.cancelar(MotivoCancelamento.PACIENTE_DESISTIU);
        em.persist(consulta);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isNotEmpty();
        assertThat(medicoPage.getContent().get(0)).isEqualTo(medico);
    }

    @Test
    @DisplayName("Deveria devolver um dos médicos disponíveis da especialidade")
    void escolherMedicoAleatorioLivreNaDataCenario6() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        var medico1 = cadastrarMedico("Médico 1", "medico1@clin.med", "123456", Especialidade.DERMATOLOGIA);
        var medico2 = cadastrarMedico("Médico 2", "medico2@clin.med", "654321", Especialidade.DERMATOLOGIA);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isNotEmpty();
        var medicoSorteado = medicoPage.getContent().get(0);
        assertThat(medicoSorteado).isIn(medico1, medico2);
    }

    @Test
    @DisplayName("Deveria devolver outro médico da especialidade quando um estiver ocupado")
    void escolherMedicoAleatorioLivreNaDataCenario7() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        var medicoOcupado = cadastrarMedico("Médico 1", "medico1@clin.med", "123456", Especialidade.DERMATOLOGIA);
        var medicoLivre = cadastrarMedico("Médico 2", "medico2@clin.med", "654321", Especialidade.DERMATOLOGIA);
        var paciente = cadastrarPaciente("Paciente", "paciente@email.com", "00000000000");

        cadastrarConsulta(medicoOcupado, paciente, proximaSegundaAs10);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isNotEmpty();
        assertThat(medicoPage.getContent().get(0)).isEqualTo(medicoLivre);
    }

    @Test
    @DisplayName("Deveria devolver médico quando ele tiver consulta em outro horário")
    void escolherMedicoAleatorioLivreNaDataCenario8() {
        var proximaSegundaAs10 = LocalDate.now()
                .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
                .atTime(10, 0);

        var proximaSegundaAs11 = proximaSegundaAs10.plusHours(1);

        var medico = cadastrarMedico("Médico", "medico@clin.med", "123456", Especialidade.DERMATOLOGIA);
        var paciente = cadastrarPaciente("Paciente", "paciente@email.com", "00000000000");

        cadastrarConsulta(medico, paciente, proximaSegundaAs11);

        Page<Medico> medicoPage = repository.escolherMedicoAleatorioLivreNaData(
                Especialidade.DERMATOLOGIA,
                proximaSegundaAs10,
                PageRequest.of(0, 1)
        );

        assertThat(medicoPage).isNotEmpty();
        assertThat(medicoPage.getContent().get(0)).isEqualTo(medico);
    }

    private void cadastrarConsulta(Medico medico, Paciente paciente, LocalDateTime data) {
        em.persist(new Consulta(medico, paciente, data));
    }

    private Medico cadastrarMedico(String nome, String email, String crm, Especialidade especialidade) {
        var medico = new Medico(dadosMedico(nome, email, crm, especialidade));
        em.persist(medico);
        return medico;
    }

    private Paciente cadastrarPaciente(String nome, String email, String cpf) {
        var paciente = new Paciente(dadosPaciente(nome, email, cpf));
        em.persist(paciente);
        return paciente;
    }

    private DadosCadastroMedico dadosMedico(String nome, String email, String crm, Especialidade especialidade) {
        return new DadosCadastroMedico(
                nome,
                email,
                "81775433890",
                crm,
                especialidade,
                dadosEndereco()
        );
    }

    private DadosCadastroPaciente dadosPaciente(String nome, String email, String cpf) {
        return new DadosCadastroPaciente(
                nome,
                email,
                "36840283765",
                cpf,
                dadosEndereco()
        );
    }

    private DadosEndereco dadosEndereco() {
        return new DadosEndereco(
                "Rua São Paulo",
                "Bairro",
                "00000000",
                "Brasilia",
                "DF",
                null,
                "123"
        );
    }
}
