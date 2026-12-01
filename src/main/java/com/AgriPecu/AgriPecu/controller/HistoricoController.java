package com.AgriPecu.AgriPecu.controller;

import com.AgriPecu.AgriPecu.dto.ConsultaClimaResponse;
import com.AgriPecu.AgriPecu.service.ConsultaClimaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HistoricoController {

    private final ConsultaClimaService consultaClimaService;

    public HistoricoController(ConsultaClimaService consultaClimaService) {
        this.consultaClimaService = consultaClimaService;
    }

    @GetMapping("/historico")
    public List<ConsultaClimaResponse> listarHistorico() {
        return consultaClimaService.getAllConsultas().stream()
                .map(ConsultaClimaResponse::de)
                .toList();
    }
}
