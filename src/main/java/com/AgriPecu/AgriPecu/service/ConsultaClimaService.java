package com.AgriPecu.AgriPecu.service;

import com.AgriPecu.AgriPecu.exception.RecursoNaoEncontradoException;
import com.AgriPecu.AgriPecu.model.ConsultaClima;
import com.AgriPecu.AgriPecu.repository.ConsultaClimaRepository;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheNames = "consultasClima")
public class ConsultaClimaService {

    private final ConsultaClimaRepository consultaClimaRepository;

    public ConsultaClimaService(ConsultaClimaRepository consultaClimaRepository) {
        this.consultaClimaRepository = consultaClimaRepository;
    }

    @Cacheable(key = "'allConsultas'")
    public List<ConsultaClima> getAllConsultas() {
        return consultaClimaRepository.findAll();
    }

    @Cacheable(key = "#id")
    public ConsultaClima getConsultaById(Long id) {
        return consultaClimaRepository.findById(id)
                .orElseThrow(() -> naoEncontrada(id));
    }

    @CacheEvict(allEntries = true)
    public ConsultaClima createConsulta(ConsultaClima consulta) {
        return consultaClimaRepository.save(consulta);
    }

    @CacheEvict(allEntries = true)
    public ConsultaClima updateConsulta(Long id, ConsultaClima consultaDetails) {
        ConsultaClima consulta = getConsultaById(id);
        consulta.setCidade(consultaDetails.getCidade());
        consulta.setTipo(consultaDetails.getTipo());
        consulta.setAtividade(consultaDetails.getAtividade());
        consulta.setRecomendacao(consultaDetails.getRecomendacao());
        consulta.setCondicoesAtuais(consultaDetails.getCondicoesAtuais());
        consulta.setAvaliacao(consultaDetails.getAvaliacao());
        consulta.setUsuario(consultaDetails.getUsuario());
        return consultaClimaRepository.save(consulta);
    }

    @CacheEvict(allEntries = true)
    public void deleteConsulta(Long id) {
        consultaClimaRepository.deleteById(id);
    }

    private static RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("Consulta de Clima não encontrada com o ID: " + id);
    }

    @Cacheable(key = "'byCidade-' + #cidade.toLowerCase()")
    public List<ConsultaClima> getConsultasByCidade(String cidade) {
        return consultaClimaRepository.findByCidadeIgnoreCase(cidade);
    }

    @Cacheable(key = "'byUsuario-' + #usuarioId")
    public List<ConsultaClima> getConsultasByUsuario(Long usuarioId) {
        return consultaClimaRepository.findByUsuarioId(usuarioId);
    }
}
