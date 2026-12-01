package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.AgriPecu.AgriPecu.exception.RecursoNaoEncontradoException;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.repository.ConsultaClimaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultaClimaServiceTest {

    @Mock
    private ConsultaClimaRepository consultaClimaRepository;

    @InjectMocks
    private ConsultaClimaService consultaClimaService;

    private static ConsultaClima consulta(String cidade) {
        return ConsultaClima.deRecomendacao(cidade, "agricultura", "colheita", "Clima ideal", "céu limpo, 25.0°C");
    }

    @Test
    void deveListarTodasAsConsultas() {
        List<ConsultaClima> consultas = List.of(consulta("Criciúma"));
        when(consultaClimaRepository.findAll()).thenReturn(consultas);

        assertEquals(consultas, consultaClimaService.getAllConsultas());
    }

    @Test
    void deveBuscarConsultaPorId() {
        ConsultaClima consulta = consulta("Criciúma");
        when(consultaClimaRepository.findById(1L)).thenReturn(Optional.of(consulta));

        assertSame(consulta, consultaClimaService.getConsultaById(1L));
    }

    @Test
    void deveFalharAoBuscarConsultaInexistente() {
        when(consultaClimaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> consultaClimaService.getConsultaById(99L));
    }

    @Test
    void deveCriarConsulta() {
        ConsultaClima consulta = consulta("Criciúma");
        when(consultaClimaRepository.save(consulta)).thenReturn(consulta);

        assertSame(consulta, consultaClimaService.createConsulta(consulta));
    }

    @Test
    void deveAtualizarTodosOsCamposDaConsulta() {
        ConsultaClima existente = consulta("Criciúma");
        ConsultaClima novosDados = ConsultaClima.deRecomendacao("Tubarão", "pecuaria", "leite", "Ideal", "nublado, 20.0°C");
        novosDados.setAvaliacao("Clima favorável para atividades no campo.");
        when(consultaClimaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(consultaClimaRepository.save(existente)).thenReturn(existente);

        ConsultaClima atualizada = consultaClimaService.updateConsulta(1L, novosDados);

        assertEquals("Tubarão", atualizada.getCidade());
        assertEquals("pecuaria", atualizada.getTipo());
        assertEquals("leite", atualizada.getAtividade());
        assertEquals("Ideal", atualizada.getRecomendacao());
        assertEquals("nublado, 20.0°C", atualizada.getCondicoesAtuais());
        assertEquals("Clima favorável para atividades no campo.", atualizada.getAvaliacao());
    }

    @Test
    void deveFalharAoAtualizarConsultaInexistente() {
        when(consultaClimaRepository.findById(99L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException erro = assertThrows(RecursoNaoEncontradoException.class,
                () -> consultaClimaService.updateConsulta(99L, consulta("X")));

        assertEquals("Consulta de Clima não encontrada com o ID: 99", erro.getMessage());
        verify(consultaClimaRepository, never()).save(any(ConsultaClima.class));
    }

    @Test
    void deveRemoverConsulta() {
        consultaClimaService.deleteConsulta(1L);

        verify(consultaClimaRepository).deleteById(1L);
    }

    @Test
    void deveFiltrarConsultasPorCidade() {
        List<ConsultaClima> consultas = List.of(consulta("Criciúma"));
        when(consultaClimaRepository.findByCidadeIgnoreCase("criciúma")).thenReturn(consultas);

        assertEquals(consultas, consultaClimaService.getConsultasByCidade("criciúma"));
    }

    @Test
    void deveFiltrarConsultasPorUsuario() {
        List<ConsultaClima> consultas = List.of(consulta("Criciúma"));
        when(consultaClimaRepository.findByUsuarioId(7L)).thenReturn(consultas);

        assertEquals(consultas, consultaClimaService.getConsultasByUsuario(7L));
    }
}
