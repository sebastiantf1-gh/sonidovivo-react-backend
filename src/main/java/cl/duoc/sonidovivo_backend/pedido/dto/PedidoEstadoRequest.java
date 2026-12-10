package cl.duoc.sonidovivo_backend.pedido.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoEstadoRequest(
        @Schema(description = "Nuevo estado del pedido", example = "Despachado", allowableValues = {"En preparación", "Despachado", "Entregado", "Cancelado"})
        @NotBlank(message = "El estado es obligatorio")
        String estado,

        @Schema(description = "Código de seguimiento del despacho (opcional; si se omite al despachar, el servidor genera uno automático)", example = "SEG-2026A1B2")
        @Size(max = 60, message = "El código de seguimiento no puede superar los 60 caracteres")
        String codigoSeguimiento
) {
    public PedidoEstadoRequest(String estado) {
        this(estado, null);
    }
}