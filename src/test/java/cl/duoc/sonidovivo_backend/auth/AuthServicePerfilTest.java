package cl.duoc.sonidovivo_backend.auth;

import cl.duoc.sonidovivo_backend.auth.dto.PerfilUpdateRequest;
import cl.duoc.sonidovivo_backend.auth.dto.UsuarioResponse;
import cl.duoc.sonidovivo_backend.auth.security.JwtService;
import cl.duoc.sonidovivo_backend.auth.service.AuthService;
import cl.duoc.sonidovivo_backend.model.Rol;
import cl.duoc.sonidovivo_backend.model.Usuario;
import cl.duoc.sonidovivo_backend.repository.RolRepository;
import cl.duoc.sonidovivo_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServicePerfilTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private JwtService jwtService;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void preparar() {
        usuario = Usuario.builder()
                .idUsuario(7L)
                .nombreUsuario("Ana")
                .apellidoUsuario("Soto")
                .email("ana@duoc.cl")
                .password("hash")
                .numeroTelefono("111")
                .idRol(3L)
                .build();
    }

    private PerfilUpdateRequest solicitud(String nombre, String apellido, String telefono) {
        PerfilUpdateRequest r = new PerfilUpdateRequest();
        r.setNombre(nombre);
        r.setApellido(apellido);
        r.setNumeroTelefono(telefono);
        return r;
    }

    @Test
    void actualizaSoloDatosPersonalesYConservaRolCorreoYClave() {
        Rol cliente = new Rol();
        cliente.setId(3L);
        cliente.setNombreRol("Cliente");
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        when(rolRepository.findById(3L)).thenReturn(Optional.of(cliente));

        UsuarioResponse r = authService.actualizarPerfil(7L, solicitud("  Ana María ", " Soto Pérez ", " 912345678 "));

        assertEquals("Ana María", r.getNombre());
        assertEquals("Soto Pérez", r.getApellido());
        assertEquals("912345678", r.getNumeroTelefono());
        assertEquals("Cliente", r.getRol());
        assertEquals("ana@duoc.cl", r.getEmail());
        assertEquals("hash", usuario.getPassword());
        assertEquals(3L, usuario.getIdRol());
    }

    @Test
    void telefonoEnBlancoSeGuardaComoNulo() {
        Rol cliente = new Rol();
        cliente.setId(3L);
        cliente.setNombreRol("Cliente");
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        when(rolRepository.findById(3L)).thenReturn(Optional.of(cliente));

        UsuarioResponse r = authService.actualizarPerfil(7L, solicitud("Ana", "Soto", "   "));

        assertNull(r.getNumeroTelefono());
    }

    @Test
    void sesionDeUsuarioInexistenteDevuelve401() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.actualizarPerfil(99L, solicitud("Ana", "Soto", null)));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }
}
