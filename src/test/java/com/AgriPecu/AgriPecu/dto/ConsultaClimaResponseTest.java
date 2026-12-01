package com.AgriPecu.AgriPecu.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.model.Usuario;
import org.junit.jupiter.api.Test;

class ConsultaClimaResponseTest {

    @Test
    void deveExporApenasOIdDoUsuario() {
        Usuario usuario = new Usuario("Ana", "ana@email.com", "123");
        usuario.setId(7L);
        ConsultaClima consulta = ConsultaClima.deRecomendacao("Criciuma", "agricultura", "colheita", "Ideal", "nublado, 25.0°C");
        consulta.setUsuario(usuario);

        ConsultaClimaResponse resposta = ConsultaClimaResponse.de(consulta);

        assertEquals(Long.valueOf(7L), resposta.usuarioId());
        assertEquals("Criciuma", resposta.cidade());
        assertEquals("Ideal", resposta.recomendacao());
        assertEquals(consulta.getDataHoraConsulta(), resposta.dataHoraConsulta());
    }

    @Test
    void deveAceitarConsultaSemUsuario() {
        ConsultaClima consulta = ConsultaClima.deAvaliacao("Criciuma", "nublado, 25.0°C", "Favorável");

        assertNull(ConsultaClimaResponse.de(consulta).usuarioId());
    }
}
