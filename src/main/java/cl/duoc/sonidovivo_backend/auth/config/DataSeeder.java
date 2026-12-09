package cl.duoc.sonidovivo_backend.auth.config;

import cl.duoc.sonidovivo_backend.model.Rol;
import cl.duoc.sonidovivo_backend.model.Usuario;
import cl.duoc.sonidovivo_backend.repository.RolRepository;
import cl.duoc.sonidovivo_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// cuentas iniciales sembradas al arrancar si no existen (contraseñas definidas vía variables de entorno).
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${seed.admin.password:}")
    private String adminPassword;

    @Value("${seed.vendedor.password:}")
    private String vendedorPassword;

    @Value("${seed.cliente.password:}")
    private String clientePassword;

    @Override
    public void run(String... args) {
        crearSiNoExiste("Admin", "SonidoVivo", "admin@duoc.cl", adminPassword, "+56911111111", "Administrador");
        crearSiNoExiste("Vendedor", "SonidoVivo", "vendedor@duoc.cl", vendedorPassword, "+56922222222", "Vendedor");
        crearSiNoExiste("Cliente", "SonidoVivo", "cliente@gmail.com", clientePassword, "+56933333333", "Cliente");
    }

    private void crearSiNoExiste(String nombre, String apellido, String email,
                                 String passwordPlano, String telefono, String nombreRol) {
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        if (passwordPlano == null || passwordPlano.isBlank()) {
            log.warn("No se sembró el usuario {} porque falta configurar su variable de entorno de contraseña.", email);
            return;
        }

        Rol rol = rolRepository.findByNombreRol(nombreRol)
                .orElseThrow(() -> new IllegalStateException("Falta el rol " + nombreRol + " en la BD"));

        Usuario usuario = Usuario.builder()
                .nombreUsuario(nombre)
                .apellidoUsuario(apellido)
                .email(email)
                .numeroTelefono(telefono)
                .password(passwordEncoder.encode(passwordPlano))
                .idRol(rol.getId())
                .build();

        usuarioRepository.save(usuario);
    }
}