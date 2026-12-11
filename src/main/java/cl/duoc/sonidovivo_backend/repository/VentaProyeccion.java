package cl.duoc.sonidovivo_backend.repository;

import java.time.LocalDateTime;

// Proyección liviana de pedido para reportes: evita cargar los detalles de cada pedido.
public interface VentaProyeccion {
    LocalDateTime getFecha();
    String getEstado();
    Integer getTotal();
}
