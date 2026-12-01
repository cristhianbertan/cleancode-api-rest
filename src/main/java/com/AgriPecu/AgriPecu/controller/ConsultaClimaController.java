package com.AgriPecu.AgriPecu.controller;

import com.AgriPecu.AgriPecu.dto.ConsultaClimaResponse;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.service.ConsultaClimaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/consultas")
public class ConsultaClimaController {

    private final ConsultaClimaService consultaClimaService;

    public ConsultaClimaController(ConsultaClimaService consultaClimaService) {
        this.consultaClimaService = consultaClimaService;
    }

    @GetMapping
    public List<ConsultaClimaResponse> getAllConsultas() {
        return paraResposta(consultaClimaService.getAllConsultas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaClimaResponse> getConsultaById(@PathVariable Long id) {
        return ResponseEntity.ok(ConsultaClimaResponse.de(consultaClimaService.getConsultaById(id)));
    }

    @PostMapping
    public ResponseEntity<ConsultaClimaResponse> createConsulta(@RequestBody ConsultaClima consulta) {
        ConsultaClima createdConsulta = consultaClimaService.createConsulta(consulta);
        return ResponseEntity.status(HttpStatus.CREATED).body(ConsultaClimaResponse.de(createdConsulta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConsultaClimaResponse> updateConsulta(@PathVariable Long id,
                                                                @RequestBody ConsultaClima consultaDetails) {
        ConsultaClima updatedConsulta = consultaClimaService.updateConsulta(id, consultaDetails);
        return ResponseEntity.ok(ConsultaClimaResponse.de(updatedConsulta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConsulta(@PathVariable Long id) {
        consultaClimaService.deleteConsulta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cidade/{cidade}")
    public List<ConsultaClimaResponse> getConsultasByCidade(@PathVariable String cidade) {
        return paraResposta(consultaClimaService.getConsultasByCidade(cidade));
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<ConsultaClimaResponse> getConsultasByUsuario(@PathVariable Long usuarioId) {
        return paraResposta(consultaClimaService.getConsultasByUsuario(usuarioId));
    }

    private static List<ConsultaClimaResponse> paraResposta(List<ConsultaClima> consultas) {
        return consultas.stream().map(ConsultaClimaResponse::de).toList();
    }
}
