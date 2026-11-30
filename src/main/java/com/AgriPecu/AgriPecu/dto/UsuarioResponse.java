package com.AgriPecu.AgriPecu.dto;

import com.AgriPecu.AgriPecu.model.Usuario;

/** Representação pública de um usuário. A senha nunca sai na resposta. */
public record UsuarioResponse(Long id, String nome, String email) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
