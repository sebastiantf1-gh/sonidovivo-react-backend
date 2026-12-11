package cl.duoc.sonidovivo_backend.reporte.dto;

import java.time.LocalDate;
import java.util.List;

// items trae los 4 estados (incluso en cero). totalPedidos cuenta todos; totalVentas excluye Cancelados.
public record ReporteEstadoResponse(
        LocalDate desde,
        LocalDate hasta,
        long totalPedidos,
        long totalVentas,
        List<VentaEstadoItem> items
) {}
