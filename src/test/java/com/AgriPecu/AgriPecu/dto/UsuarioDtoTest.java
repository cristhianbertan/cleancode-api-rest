package com.AgriPecu.AgriPecu.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.AgriPecu.AgriPecu.model.Usuario;
import org.junit.jupiter.api.Test;

class UsuarioDtoTest {

    @Test
    void requestDeveGerarEntidadeComTodosOsCampos() {
        Usuario usuario = new UsuarioRequest("Ana", "ana@email.com", "123").paraEntidade();

        assertEquals("Ana", usuario.getNome());
        assertEquals("ana@email.com", usuario.getEmail());
        assertEquals("123", usuario.getSenha());
    }

    @Test
    void responseDeveCopiarDadosPublicos() {
        Usuario usuario = new Usuario("Ana", "ana@email.com", "123");
        usuario.setId(1L);

        assertEquals(new UsuarioResponse(1L, "Ana", "ana@email.com"), UsuarioResponse.de(usuario));
    }
}
