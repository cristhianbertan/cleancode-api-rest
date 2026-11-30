package com.AgriPecu.AgriPecu.dto;

import com.AgriPecu.AgriPecu.model.Usuario;

/** Dados recebidos para criar ou atualizar um usuário. */
public record UsuarioRequest(String nome, String email, String senha) {

    public Usuario paraEntidade() {
        return new Usuario(nome, email, senha);
    }
}
