package com.AgriPecu.AgriPecu.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.AgriPecu.AgriPecu.model.ClimaAvaliacaoResponse;
import com.AgriPecu.AgriPecu.model.ClimaRequest;
import com.AgriPecu.AgriPecu.model.ClimaResponse;
import com.AgriPecu.AgriPecu.service.ClimaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClimaController.class)
class ClimaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClimaService climaService;

    @Test
    void deveDevolverRecomendacao() throws Exception {
        when(climaService.gerarRecomendacao(any(ClimaRequest.class)))
                .thenReturn(new ClimaResponse("Criciuma", "nublado, 25.0", "Clima ideal para colheita."));

        mockMvc.perform(post("/clima").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cidade\":\"Criciuma\",\"tipo\":\"agricultura\",\"atividade\":\"colheita\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cidade").value("Criciuma"))
                .andExpect(jsonPath("$.condicoesAtuais").value("nublado, 25.0"))
                .andExpect(jsonPath("$.recomendacao").value("Clima ideal para colheita."));
    }

    @Test
    void deveDevolverAvaliacao() throws Exception {
        when(climaService.avaliarClima("Criciuma"))
                .thenReturn(new ClimaAvaliacaoResponse("Criciuma", "nublado, 25.0", "Clima ideal."));

        mockMvc.perform(post("/avaliar").contentType(MediaType.APPLICATION_JSON).content("{\"cidade\":\"Criciuma\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cidade").value("Criciuma"))
                .andExpect(jsonPath("$.clima").value("nublado, 25.0"))
                .andExpect(jsonPath("$.avaliacao").value("Clima ideal."));
    }
}
