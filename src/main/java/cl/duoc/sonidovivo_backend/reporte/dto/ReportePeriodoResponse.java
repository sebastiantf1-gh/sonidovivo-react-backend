package cl.duoc.sonidovivo_backend.reporte.dto;

import java.time.LocalDate;
import java.util.List;

// Los totales excluyen los pedidos Cancelados (no son ventas efectivas).
public record ReportePeriodoResponse(
        LocalDate desde,
        LocalDate hasta,
        String agrupacion,
        long totalPedidos,
        long totalVentas,
        List<VentaPeriodoItem> items
) {}
