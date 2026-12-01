package com.AgriPecu.AgriPecu.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.AgriPecu.AgriPecu.exception.RecursoNaoEncontradoException;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.service.ConsultaClimaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ConsultaClimaController.class)
@Import(TratamentoErrosHandler.class)
class ConsultaClimaControllerTest {

    private static final String JSON_CONSULTA = "{\"cidade\":\"Criciuma\",\"tipo\":\"agricultura\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultaClimaService consultaClimaService;

    private static ConsultaClima consulta() {
        ConsultaClima consulta = ConsultaClima.deRecomendacao("Criciuma", "agricultura", "colheita", "Clima ideal", "nublado, 25.0");
        consulta.setId(1L);
        return consulta;
    }

    @Test
    void deveListarConsultas() throws Exception {
        when(consultaClimaService.getAllConsultas()).thenReturn(List.of(consulta()));

        mockMvc.perform(get("/consultas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cidade").value("Criciuma"))
                .andExpect(jsonPath("$[0].atividade").value("colheita"));
    }

    @Test
    void deveBuscarConsultaPorId() throws Exception {
        when(consultaClimaService.getConsultaById(1L)).thenReturn(consulta());

        mockMvc.perform(get("/consultas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recomendacao").value("Clima ideal"));
    }

    @Test
    void deveResponder404ParaConsultaInexistente() throws Exception {
        when(consultaClimaService.getConsultaById(99L))
                .thenThrow(new RecursoNaoEncontradoException("Consulta de Clima não encontrada com o ID: 99"));

        mockMvc.perform(get("/consultas/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarConsulta() throws Exception {
        when(consultaClimaService.createConsulta(any(ConsultaClima.class))).thenReturn(consulta());

        mockMvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content(JSON_CONSULTA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveAtualizarConsulta() throws Exception {
        when(consultaClimaService.updateConsulta(eq(1L), any(ConsultaClima.class))).thenReturn(consulta());

        mockMvc.perform(put("/consultas/1").contentType(MediaType.APPLICATION_JSON).content(JSON_CONSULTA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("agricultura"));
    }

    @Test
    void deveResponder404AoAtualizarConsultaInexistente() throws Exception {
        when(consultaClimaService.updateConsulta(eq(99L), any(ConsultaClima.class)))
                .thenThrow(new RecursoNaoEncontradoException("Consulta de Clima não encontrada com o ID: 99"));

        mockMvc.perform(put("/consultas/99").contentType(MediaType.APPLICATION_JSON).content(JSON_CONSULTA))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRemoverConsulta() throws Exception {
        mockMvc.perform(delete("/consultas/1"))
                .andExpect(status().isNoContent());

        verify(consultaClimaService).deleteConsulta(1L);
    }

    @Test
    void deveFiltrarPorCidade() throws Exception {
        when(consultaClimaService.getConsultasByCidade("Criciuma")).thenReturn(List.of(consulta()));

        mockMvc.perform(get("/consultas/cidade/Criciuma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cidade").value("Criciuma"));
    }

    @Test
    void deveFiltrarPorUsuario() throws Exception {
        when(consultaClimaService.getConsultasByUsuario(7L)).thenReturn(List.of(consulta()));

        mockMvc.perform(get("/consultas/usuario/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }
}
