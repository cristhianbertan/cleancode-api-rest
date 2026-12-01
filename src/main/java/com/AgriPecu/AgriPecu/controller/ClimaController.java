package com.AgriPecu.AgriPecu.controller;

import com.AgriPecu.AgriPecu.dto.ClimaAvaliacaoRequest;
import com.AgriPecu.AgriPecu.dto.ClimaAvaliacaoResponse;
import com.AgriPecu.AgriPecu.dto.ClimaRequest;
import com.AgriPecu.AgriPecu.dto.ClimaResponse;
import com.AgriPecu.AgriPecu.service.ClimaService;
import org.springframework.web.bind.annotation.*;

@RestController
public class ClimaController {

    private final ClimaService climaService;

    public ClimaController(ClimaService climaService) {
        this.climaService = climaService;
    }

    @PostMapping("/clima")
    public ClimaResponse obterRecomendacao(@RequestBody ClimaRequest request) {
        return climaService.gerarRecomendacao(request);
    }


    @PostMapping("/avaliar")
    public ClimaAvaliacaoResponse avaliarClima(@RequestBody ClimaAvaliacaoRequest request) {
        return climaService.avaliarClima(request.cidade());
    }

}
