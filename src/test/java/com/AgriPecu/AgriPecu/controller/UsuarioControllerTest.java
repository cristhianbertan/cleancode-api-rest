package com.AgriPecu.AgriPecu.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.AgriPecu.AgriPecu.exception.RecursoNaoEncontradoException;
import com.AgriPecu.AgriPecu.model.Usuario;
import com.AgriPecu.AgriPecu.service.UsuarioService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UsuarioController.class)
@Import(TratamentoErrosHandler.class)
class UsuarioControllerTest {

    private static final String NAO_ENCONTRADO = "Usuário não encontrado.";
    private static final String JSON_USUARIO = "{\"nome\":\"Ana\",\"email\":\"ana@email.com\",\"senha\":\"123\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    private static Usuario ana() {
        Usuario usuario = new Usuario("Ana", "ana@email.com", "123");
        usuario.setId(1L);
        return usuario;
    }

    @Test
    void deveListarUsuarios() throws Exception {
        when(usuarioService.getAllUsuarios()).thenReturn(List.of(ana()));

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Ana"))
                .andExpect(jsonPath("$[0].email").value("ana@email.com"))
                .andExpect(jsonPath("$[0].senha").doesNotExist());
    }

    @Test
    void deveBuscarUsuarioPorId() throws Exception {
        when(usuarioService.getUsuarioById(1L)).thenReturn(ana());

        mockMvc.perform(get("/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveResponder404ParaUsuarioInexistente() throws Exception {
        when(usuarioService.getUsuarioById(99L)).thenThrow(new RecursoNaoEncontradoException(NAO_ENCONTRADO));

        mockMvc.perform(get("/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarUsuario() throws Exception {
        when(usuarioService.createUsuario(any(Usuario.class))).thenReturn(ana());

        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveAtualizarUsuario() throws Exception {
        when(usuarioService.updateUsuario(eq(1L), any(Usuario.class))).thenReturn(ana());

        mockMvc.perform(put("/usuarios/1").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@email.com"));
    }

    @Test
    void deveResponder404AoAtualizarUsuarioInexistente() throws Exception {
        when(usuarioService.updateUsuario(eq(99L), any(Usuario.class)))
                .thenThrow(new RecursoNaoEncontradoException(NAO_ENCONTRADO));

        mockMvc.perform(put("/usuarios/99").contentType(MediaType.APPLICATION_JSON).content(JSON_USUARIO))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRemoverUsuario() throws Exception {
        mockMvc.perform(delete("/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("removido com sucesso")));
    }

    @Test
    void deveResponder404AoRemoverUsuarioInexistente() throws Exception {
        doThrow(new RecursoNaoEncontradoException(NAO_ENCONTRADO)).when(usuarioService).deleteUsuario(99L);

        mockMvc.perform(delete("/usuarios/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("encontrado")));
    }
}
