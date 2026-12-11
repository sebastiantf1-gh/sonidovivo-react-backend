package cl.duoc.sonidovivo_backend.reporte.controller;

import cl.duoc.sonidovivo_backend.reporte.dto.ReporteEstadoResponse;
import cl.duoc.sonidovivo_backend.reporte.dto.ReportePeriodoResponse;
import cl.duoc.sonidovivo_backend.reporte.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

// El acceso (solo Administrador y Vendedor) se aplica en SecurityConfig sobre /v1/reportes/**.
@RestController
@RequestMapping("/v1/reportes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reportes", description = "Reportes de ventas reales calculados desde los pedidos persistidos (Administrador y Vendedor)")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/ventas/periodo")
    @Operation(summary = "Ventas por período (día o mes), excluyendo pedidos Cancelados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ventas agrupadas por período"),
            @ApiResponse(responseCode = "400", description = "Fechas o agrupación inválidas"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado"),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (se requiere Administrador o Vendedor)")
    })
    public ReportePeriodoResponse ventasPorPeriodo(
            @Parameter(description = "Fecha inicial (yyyy-MM-dd). Por defecto: 30 días atrás")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final inclusiva (yyyy-MM-dd). Por defecto: hoy")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Agrupación: 'dia' (por defecto) o 'mes'")
            @RequestParam(defaultValue = "dia") String agrupacion
    ) {
        return reporteService.ventasPorPeriodo(desde, hasta, agrupacion);
    }

    @GetMapping("/ventas/estado")
    @Operation(summary = "Pedidos y montos agrupados por estado (En preparación, Despachado, Entregado, Cancelado)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ventas agrupadas por estado"),
            @ApiResponse(responseCode = "400", description = "Fechas inválidas"),
            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado"),
            @ApiResponse(responseCode = "403", description = "Rol insuficiente (se requiere Administrador o Vendedor)")
    })
    public ReporteEstadoResponse ventasPorEstado(
            @Parameter(description = "Fecha inicial (yyyy-MM-dd). Por defecto: 30 días atrás")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final inclusiva (yyyy-MM-dd). Por defecto: hoy")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta
    ) {
        return reporteService.ventasPorEstado(desde, hasta);
    }
}
