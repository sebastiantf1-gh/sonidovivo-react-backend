package cl.duoc.sonidovivo_backend.auth.controller;

import cl.duoc.sonidovivo_backend.auth.dto.PerfilUpdateRequest;
import cl.duoc.sonidovivo_backend.auth.dto.UsuarioResponse;
import cl.duoc.sonidovivo_backend.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// El id siempre sale del JWT validado: no existe forma de consultar ni editar el perfil de otra persona.
@RestController
@RequestMapping("/v1/perfil")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Perfil", description = "Consulta y edición de los datos personales del usuario autenticado")
public class PerfilController {
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "Consulta el perfil propio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil del usuario autenticado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    })
    public UsuarioResponse obtener(Authentication authentication) {
        return authService.perfil(Long.valueOf(authentication.getName()));
    }

    @PutMapping
    @Operation(summary = "Edita el perfil propio (solo nombre, apellido y teléfono; el rol no es modificable)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o campos no permitidos (rol, correo)"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado")
    })
    public UsuarioResponse actualizar(@Valid @RequestBody PerfilUpdateRequest request,
                                      Authentication authentication) {
        return authService.actualizarPerfil(Long.valueOf(authentication.getName()), request);
    }
}
