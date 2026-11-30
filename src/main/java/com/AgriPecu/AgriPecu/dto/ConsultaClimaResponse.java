package com.AgriPecu.AgriPecu.dto;

import com.AgriPecu.AgriPecu.model.ConsultaClima;
import java.time.LocalDateTime;

/** Representação de uma consulta de clima. O usuário aparece só pelo id. */
public record ConsultaClimaResponse(
        Long id,
        String cidade,
        String tipo,
        String atividade,
        String recomendacao,
        String condicoesAtuais,
        String avaliacao,
        LocalDateTime dataHoraConsulta,
        Long usuarioId) {

    public static ConsultaClimaResponse de(ConsultaClima consulta) {
        Long usuarioId = consulta.getUsuario() == null ? null : consulta.getUsuario().getId();
        return new ConsultaClimaResponse(
                consulta.getId(),
                consulta.getCidade(),
                consulta.getTipo(),
                consulta.getAtividade(),
                consulta.getRecomendacao(),
                consulta.getCondicoesAtuais(),
                consulta.getAvaliacao(),
                consulta.getDataHoraConsulta(),
                usuarioId);
    }
}
