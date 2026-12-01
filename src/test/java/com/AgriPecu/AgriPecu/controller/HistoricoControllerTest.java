package com.AgriPecu.AgriPecu.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.service.ConsultaClimaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HistoricoController.class)
class HistoricoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultaClimaService consultaClimaService;

    @Test
    void deveListarHistorico() throws Exception {
        when(consultaClimaService.getAllConsultas())
                .thenReturn(List.of(ConsultaClima.deAvaliacao("Criciuma", "nublado, 25.0", "Clima ideal.")));

        mockMvc.perform(get("/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cidade").value("Criciuma"))
                .andExpect(jsonPath("$[0].avaliacao").value("Clima ideal."));
    }
}
