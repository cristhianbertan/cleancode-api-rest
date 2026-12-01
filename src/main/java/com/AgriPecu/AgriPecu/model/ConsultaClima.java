package com.AgriPecu.AgriPecu.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultasclima")
public class ConsultaClima {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cidade;
    private String tipo;
    private String atividade;
    @Column(length = 1000)
    private String recomendacao;
    private String condicoesAtuais;
    private String avaliacao;
    private LocalDateTime dataHoraConsulta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public ConsultaClima() {
        this.dataHoraConsulta = LocalDateTime.now();
    }

    /** Consulta de recomendação (POST /clima): tipo, atividade e recomendação preenchidos. */
    public static ConsultaClima deRecomendacao(String cidade, String tipo, String atividade,
                                               String recomendacao, String condicoesAtuais) {
        ConsultaClima consulta = new ConsultaClima();
        consulta.cidade = cidade;
        consulta.tipo = tipo;
        consulta.atividade = atividade;
        consulta.recomendacao = recomendacao;
        consulta.condicoesAtuais = condicoesAtuais;
        return consulta;
    }

    /** Consulta de avaliação (POST /avaliar) ou registro de falha: só a avaliação preenchida. */
    public static ConsultaClima deAvaliacao(String cidade, String condicoesAtuais, String avaliacao) {
        ConsultaClima consulta = new ConsultaClima();
        consulta.cidade = cidade;
        consulta.condicoesAtuais = condicoesAtuais;
        consulta.avaliacao = avaliacao;
        return consulta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getAtividade() {
        return atividade;
    }

    public void setAtividade(String atividade) {
        this.atividade = atividade;
    }

    public String getRecomendacao() {
        return recomendacao;
    }

    public void setRecomendacao(String recomendacao) {
        this.recomendacao = recomendacao;
    }

    public String getCondicoesAtuais() {
        return condicoesAtuais;
    }

    public void setCondicoesAtuais(String condicoesAtuais) {
        this.condicoesAtuais = condicoesAtuais;
    }

    public String getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(String avaliacao) {
        this.avaliacao = avaliacao;
    }

    public LocalDateTime getDataHoraConsulta() {
        return dataHoraConsulta;
    }

    public void setDataHoraConsulta(LocalDateTime dataHoraConsulta) {
        this.dataHoraConsulta = dataHoraConsulta;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
