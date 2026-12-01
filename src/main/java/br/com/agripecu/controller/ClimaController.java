package br.com.agripecu.controller;

import br.com.agripecu.dto.ClimaAvaliacaoRequest;
import br.com.agripecu.dto.ClimaAvaliacaoResponse;
import br.com.agripecu.dto.ClimaRequest;
import br.com.agripecu.dto.ClimaResponse;
import br.com.agripecu.service.ClimaService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
