package com.AgriPecu.AgriPecu.controller;

import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.service.ConsultaClimaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consultas")
public class ConsultaClimaController {

    private final ConsultaClimaService consultaClimaService;

    public ConsultaClimaController(ConsultaClimaService consultaClimaService) {
        this.consultaClimaService = consultaClimaService;
    }

    @GetMapping
    public List<ConsultaClima> getAllConsultas() {
        return consultaClimaService.getAllConsultas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaClima> getConsultaById(@PathVariable Long id) {
        return ResponseEntity.ok(consultaClimaService.getConsultaById(id));
    }

    @PostMapping
    public ResponseEntity<ConsultaClima> createConsulta(@RequestBody ConsultaClima consulta) {
        ConsultaClima createdConsulta = consultaClimaService.createConsulta(consulta);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdConsulta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConsultaClima> updateConsulta(@PathVariable Long id, @RequestBody ConsultaClima consultaDetails) {
        ConsultaClima updatedConsulta = consultaClimaService.updateConsulta(id, consultaDetails);
        return ResponseEntity.ok(updatedConsulta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConsulta(@PathVariable Long id) {
        consultaClimaService.deleteConsulta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cidade/{cidade}")
    public List<ConsultaClima> getConsultasByCidade(@PathVariable String cidade) {
        return consultaClimaService.getConsultasByCidade(cidade);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<ConsultaClima> getConsultasByUsuario(@PathVariable Long usuarioId) {
        return consultaClimaService.getConsultasByUsuario(usuarioId);
    }
}