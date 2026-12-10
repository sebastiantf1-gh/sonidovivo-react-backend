package cl.duoc.sonidovivo_backend.pedido.controller;

import cl.duoc.sonidovivo_backend.pedido.dto.PedidoCreateRequest;
import cl.duoc.sonidovivo_backend.pedido.dto.PedidoEstadoRequest;
import cl.duoc.sonidovivo_backend.pedido.dto.PedidoResponse;
import cl.duoc.sonidovivo_backend.pedido.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/pedidos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pedidos", description = "Checkout con control de stock (409), comprobantes, historial por usuario y seguimiento de despachos")
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @Operation(
            summary = "Crea un pedido validando stock disponible y descontándolo transaccionalmente",
            description = "Calcula el total desde los precios vigentes en base de datos, bloquea los productos para evitar sobreventa y devuelve 409 si falta stock."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido creado y comprobante generado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o falta dirección de despacho", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente para uno o más productos", content = @Content)
    })
    public ResponseEntity<PedidoResponse> crear(
            @Valid @RequestBody PedidoCreateRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crear(request, authentication));
    }

    @GetMapping
    @Operation(
            summary = "Lista pedidos con filtros opcionales por usuario y estado",
            description = "Cliente solo puede ver sus propios pedidos (403 si consulta otro usuarioId); Administrador y Vendedor pueden listar todos o filtrar por usuario/estado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pedidos"),
            @ApiResponse(responseCode = "400", description = "Estado de filtro inválido", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Intento de consultar pedidos de otro usuario sin permiso", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario filtrado no encontrado", content = @Content)
    })
    public List<PedidoResponse> listar(
            Authentication authentication,
            @Parameter(description = "ID de usuario para filtrar historial (solo Admin/Vendedor o propio ID)", example = "3")
            @RequestParam(required = false) Long usuarioId,
            @Parameter(description = "Filtrar por estado del pedido", example = "Despachado")
            @RequestParam(required = false) String estado
    ) {
        return pedidoService.listar(authentication, usuarioId, estado);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Consulta el historial de pedidos de un usuario específico",
            description = "Permite a Administrador o Vendedor revisar el historial de un cliente, o a un cliente consultar únicamente su propio ID (403 si intenta ver otro)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial de pedidos del usuario"),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Sin permiso para ver pedidos de otro usuario", content = @Content),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    public List<PedidoResponse> listarPorUsuario(
            @Parameter(description = "ID del usuario cuyo historial se desea consultar", example = "3")
            @PathVariable Long usuarioId,
            Authentication authentication
    ) {
        return pedidoService.listarPorUsuario(usuarioId, authentication);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtiene el detalle y comprobante de un pedido",
            description = "Devuelve los ítems, total, modalidad de entrega y código de seguimiento. Un cliente solo puede consultar sus propios pedidos (403 ante pedidos ajenos)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle y comprobante del pedido"),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Intento de acceso a un pedido ajeno", content = @Content),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content)
    })
    public PedidoResponse obtenerPorId(
            @Parameter(description = "ID numérico del pedido", example = "1")
            @PathVariable Long id,
            Authentication authentication
    ) {
        return pedidoService.obtenerPorId(id, authentication);
    }

    @PatchMapping("/{id}/estado")
    @Operation(
            summary = "Actualiza el estado y seguimiento de un pedido (solo Administrador o Vendedor)",
            description = "Cambia el estado del pedido, registra o genera automáticamente el código de seguimiento al despachar y restituye stock si se cancela."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado y seguimiento actualizados"),
            @ApiResponse(responseCode = "400", description = "Estado o código de seguimiento inválido", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (requiere Administrador o Vendedor)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "El pedido ya se encuentra Entregado o Cancelado", content = @Content)
    })
    public PedidoResponse actualizarEstado(
            @Parameter(description = "ID numérico del pedido", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PedidoEstadoRequest request
    ) {
        return pedidoService.actualizarEstado(id, request);
    }
}