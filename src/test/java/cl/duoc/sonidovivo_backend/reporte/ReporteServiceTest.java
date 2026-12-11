package cl.duoc.sonidovivo_backend.reporte;

import cl.duoc.sonidovivo_backend.reporte.dto.ReporteEstadoResponse;
import cl.duoc.sonidovivo_backend.reporte.dto.ReportePeriodoResponse;
import cl.duoc.sonidovivo_backend.reporte.dto.VentaEstadoItem;
import cl.duoc.sonidovivo_backend.reporte.service.ReporteService;
import cl.duoc.sonidovivo_backend.repository.PedidoRepository;
import cl.duoc.sonidovivo_backend.repository.VentaProyeccion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ReporteService reporteService;

    private static final LocalDate DESDE = LocalDate.of(2026, 12, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 12, 31);

    private record Venta(LocalDateTime fecha, String estado, Integer total) implements VentaProyeccion {
        @Override public LocalDateTime getFecha() { return fecha; }
        @Override public String getEstado() { return estado; }
        @Override public Integer getTotal() { return total; }
    }

    private static Venta venta(int dia, String estado, int total) {
        return new Venta(LocalDateTime.of(2026, 12, dia, 10, 0), estado, total);
    }

    private void dadasLasVentas(Venta... ventas) {
        when(pedidoRepository.findVentasEntre(any(), any())).thenReturn(List.of(ventas));
    }

    @Test
    void ventasPorPeriodoAgrupaPorDiaYExcluyeCancelados() {
        dadasLasVentas(
                venta(2, "Entregado", 10000),
                venta(2, "En preparación", 5000),
                venta(2, "Cancelado", 99999),
                venta(5, "Despachado", 20000));

        ReportePeriodoResponse r = reporteService.ventasPorPeriodo(DESDE, HASTA, "dia");

        assertEquals("dia", r.agrupacion());
        assertEquals(3, r.totalPedidos());
        assertEquals(35000, r.totalVentas());
        assertEquals(2, r.items().size());
        assertEquals("2026-12-02", r.items().get(0).periodo());
        assertEquals(2, r.items().get(0).pedidos());
        assertEquals(15000, r.items().get(0).monto());
        assertEquals("2026-12-05", r.items().get(1).periodo());
    }

    @Test
    void ventasPorPeriodoAgrupaPorMes() {
        when(pedidoRepository.findVentasEntre(any(), any())).thenReturn(List.of(
                new Venta(LocalDateTime.of(2026, 11, 20, 9, 0), "Entregado", 1000),
                new Venta(LocalDateTime.of(2026, 12, 3, 9, 0), "Entregado", 2000),
                new Venta(LocalDateTime.of(2026, 12, 9, 9, 0), "Despachado", 3000)));

        ReportePeriodoResponse r = reporteService.ventasPorPeriodo(DESDE, HASTA, "mes");

        assertEquals(2, r.items().size());
        assertEquals("2026-11", r.items().get(0).periodo());
        assertEquals("2026-12", r.items().get(1).periodo());
        assertEquals(5000, r.items().get(1).monto());
    }

    @Test
    void ventasPorPeriodoIncluyeElDiaCompletoDeHasta() {
        dadasLasVentas();

        reporteService.ventasPorPeriodo(DESDE, HASTA, "dia");

        verify(pedidoRepository).findVentasEntre(DESDE.atStartOfDay(), HASTA.plusDays(1).atStartOfDay());
    }

    @Test
    void ventasPorPeriodoSinPedidosDevuelveListaVacia() {
        dadasLasVentas();

        ReportePeriodoResponse r = reporteService.ventasPorPeriodo(DESDE, HASTA, null);

        assertEquals("dia", r.agrupacion());
        assertEquals(0, r.totalPedidos());
        assertEquals(0, r.totalVentas());
        assertTrue(r.items().isEmpty());
    }

    @Test
    void ventasPorPeriodoSinFechasUsaUltimos30Dias() {
        dadasLasVentas();

        ReportePeriodoResponse r = reporteService.ventasPorPeriodo(null, null, "dia");

        assertEquals(LocalDate.now(), r.hasta());
        assertEquals(LocalDate.now().minusDays(29), r.desde());
    }

    @Test
    void ventasPorEstadoEntregaLosCuatroEstadosAunEnCero() {
        dadasLasVentas(
                venta(2, "Entregado", 10000),
                venta(3, "Entregado", 4000),
                venta(4, "Cancelado", 7000));

        ReporteEstadoResponse r = reporteService.ventasPorEstado(DESDE, HASTA);

        assertEquals(4, r.items().size());
        assertEquals("En preparación", r.items().get(0).estado());
        assertEquals(0, r.items().get(0).pedidos());
        VentaEstadoItem entregados = r.items().get(2);
        assertEquals("Entregado", entregados.estado());
        assertEquals(2, entregados.pedidos());
        assertEquals(14000, entregados.monto());
        assertEquals(3, r.totalPedidos());
        assertEquals(14000, r.totalVentas());
    }

    @Test
    void rechazaRangoInvertido() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reporteService.ventasPorPeriodo(HASTA, DESDE, "dia"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void rechazaRangoMayorAUnAnio() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reporteService.ventasPorEstado(LocalDate.of(2024, 1, 1), LocalDate.of(2026, 1, 1)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void rechazaAgrupacionInvalida() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> reporteService.ventasPorPeriodo(DESDE, HASTA, "semana"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
