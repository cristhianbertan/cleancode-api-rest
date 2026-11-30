package com.AgriPecu.AgriPecu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.AgriPecu.AgriPecu.model.Usuario;
import com.AgriPecu.AgriPecu.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveListarTodosOsUsuarios() {
        List<Usuario> usuarios = List.of(new Usuario("Ana", "ana@email.com", "123"));
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        assertEquals(usuarios, usuarioService.getAllUsuarios());
    }

    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = new Usuario("Ana", "ana@email.com", "123");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertEquals(Optional.of(usuario), usuarioService.getUsuarioById(1L));
    }

    @Test
    void deveCriarUsuario() {
        Usuario usuario = new Usuario("Ana", "ana@email.com", "123");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        assertSame(usuario, usuarioService.createUsuario(usuario));
    }

    @Test
    void deveAtualizarUsuarioExistente() {
        Usuario existente = new Usuario("Ana", "ana@email.com", "123");
        Usuario novosDados = new Usuario("Ana Maria", "ana.maria@email.com", "456");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(existente)).thenReturn(existente);

        Usuario atualizado = usuarioService.updateUsuario(1L, novosDados);

        assertEquals("Ana Maria", atualizado.getNome());
        assertEquals("ana.maria@email.com", atualizado.getEmail());
        assertEquals("456", atualizado.getSenha());
    }

    @Test
    void deveRetornarNuloAoAtualizarUsuarioInexistente() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(usuarioService.updateUsuario(99L, new Usuario("X", "x@email.com", "1")));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveRemoverUsuarioExistente() {
        when(usuarioRepository.existsById(1L)).thenReturn(true);

        assertTrue(usuarioService.deleteUsuario(1L));
        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void deveInformarFalhaAoRemoverUsuarioInexistente() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);

        assertFalse(usuarioService.deleteUsuario(99L));
        verify(usuarioRepository, never()).deleteById(99L);
    }
}
