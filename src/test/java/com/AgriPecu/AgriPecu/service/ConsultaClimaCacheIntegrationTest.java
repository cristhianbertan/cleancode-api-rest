package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.AgriPecu.AgriPecu.model.ConsultaClima;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Usa o contexto completo (H2 + Caffeine) para verificar a invalidação do cache. */
@SpringBootTest
class ConsultaClimaCacheIntegrationTest {

    @Autowired
    private ConsultaClimaService consultaClimaService;

    private ConsultaClima criarConsulta(String recomendacao) {
        return consultaClimaService.createConsulta(
                ConsultaClima.deRecomendacao("Criciuma", "agricultura", "colheita", recomendacao, "nublado, 25.0°C"));
    }

    private static boolean contem(List<ConsultaClima> consultas, Long id) {
        return consultas.stream().anyMatch(consulta -> consulta.getId().equals(id));
    }

    private static String recomendacaoDa(List<ConsultaClima> consultas, Long id) {
        return consultas.stream()
                .filter(consulta -> consulta.getId().equals(id))
                .findFirst()
                .map(ConsultaClima::getRecomendacao)
                .orElse(null);
    }

    @Test
    void listagemEmCacheDeveRefletirAtualizacao() {
        ConsultaClima salva = criarConsulta("Antes");
        assertEquals("Antes", recomendacaoDa(consultaClimaService.getAllConsultas(), salva.getId()));

        consultaClimaService.updateConsulta(salva.getId(),
                ConsultaClima.deRecomendacao("Criciuma", "agricultura", "colheita", "Depois", "nublado, 25.0°C"));

        assertEquals("Depois", recomendacaoDa(consultaClimaService.getAllConsultas(), salva.getId()));
    }

    @Test
    void listagemEmCacheDeveRefletirRemocao() {
        ConsultaClima salva = criarConsulta("Remover");
        assertTrue(contem(consultaClimaService.getAllConsultas(), salva.getId()));

        consultaClimaService.deleteConsulta(salva.getId());

        assertFalse(contem(consultaClimaService.getAllConsultas(), salva.getId()));
    }
}
