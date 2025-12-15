package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.repositorio.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario1;
    private Usuario usuario2;

    @BeforeEach
    void setUp() {
        usuario1 = new Usuario();
        usuario1.setIdUsuario(1L);
        usuario1.setNombre("Juan");
        usuario1.setApellido("Pérez");
        usuario1.setUsername("jperez");
        usuario1.setCorreo("juan@example.com");
        usuario1.setPassword("$2a$10$hashedPassword");
        usuario1.setRol("USER");
        usuario1.setEstado("ACTIVO");

        usuario2 = new Usuario();
        usuario2.setIdUsuario(2L);
        usuario2.setNombre("María");
        usuario2.setApellido("González");
        usuario2.setUsername("mgonzalez");
        usuario2.setCorreo("maria@example.com");
        usuario2.setPassword("$2a$10$hashedPassword");
        usuario2.setRol("ADMIN");
        usuario2.setEstado("ACTIVO");
    }

    @Test
    void testLoadUserByUsernameExistente() {
        when(usuarioRepository.findByUsername("jperez")).thenReturn(usuario1);

        UserDetails userDetails = usuarioService.loadUserByUsername("jperez");

        assertNotNull(userDetails);
        assertEquals("jperez", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        verify(usuarioRepository, times(1)).findByUsername("jperez");
    }

    @Test
    void testLoadUserByUsernameNoExistente() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> {
            usuarioService.loadUserByUsername("noexiste");
        });

        verify(usuarioRepository, times(1)).findByUsername("noexiste");
    }

    @Test
    void testGuardarUsuario() {
        when(passwordEncoder.encode(any(String.class))).thenReturn("$2a$10$newHashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario1);

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setPassword("plainPassword");

        Usuario resultado = usuarioService.guardarUsuario(nuevoUsuario);

        assertNotNull(resultado);
        verify(passwordEncoder, times(1)).encode("plainPassword");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void testEliminarUsuario() {
        doNothing().when(usuarioRepository).deleteById(1L);

        usuarioService.eliminarUsuario(1L);

        verify(usuarioRepository, times(1)).deleteById(1L);
    }

    @Test
    void testListarUsuarios() {
        List<Usuario> usuarios = Arrays.asList(usuario1, usuario2);
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        List<Usuario> resultado = usuarioService.listarUsuarios();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
    }

    @Test
    void testObtenerUsuarioPorIdExistente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario1));

        Usuario resultado = usuarioService.obtenerUsuarioPorId(1L);

        assertNotNull(resultado);
        assertEquals("Juan", resultado.getNombre());
        verify(usuarioRepository, times(1)).findById(1L);
    }

    @Test
    void testObtenerUsuarioPorIdNoExistente() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        Usuario resultado = usuarioService.obtenerUsuarioPorId(99L);

        assertNull(resultado);
        verify(usuarioRepository, times(1)).findById(99L);
    }

    @Test
    void testUsuarioConRolAdmin() {
        when(usuarioRepository.findByUsername("mgonzalez")).thenReturn(usuario2);

        UserDetails userDetails = usuarioService.loadUserByUsername("mgonzalez");

        assertNotNull(userDetails);
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
}
