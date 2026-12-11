package cl.duoc.sonidovivo_backend.reporte.dto;

// periodo: "2026-12-10" (agrupación por día) o "2026-12" (agrupación por mes).
public record VentaPeriodoItem(String periodo, long pedidos, long monto) {}
