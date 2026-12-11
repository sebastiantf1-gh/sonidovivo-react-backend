package cl.duoc.sonidovivo_backend.reporte.service;

import cl.duoc.sonidovivo_backend.reporte.dto.*;
import cl.duoc.sonidovivo_backend.repository.PedidoRepository;
import cl.duoc.sonidovivo_backend.repository.VentaProyeccion;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Reportes calculados sobre los pedidos persistidos en MySQL.
@Service
@RequiredArgsConstructor
public class ReporteService {

    static final String ESTADO_CANCELADO = "Cancelado";
    static final List<String> ESTADOS = List.of("En preparación", "Despachado", "Entregado", ESTADO_CANCELADO);
    static final int DIAS_POR_DEFECTO = 30;
    static final int DIAS_MAXIMOS = 366;

    private final PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public ReportePeriodoResponse ventasPorPeriodo(LocalDate desde, LocalDate hasta, String agrupacion) {
        String modo = agrupacion == null ? "dia" : agrupacion.trim().toLowerCase();
        if (!modo.equals("dia") && !modo.equals("mes")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Agrupación inválida. Valores permitidos: 'dia' o 'mes'");
        }
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.minusDays(DIAS_POR_DEFECTO - 1L);
        validarRango(inicio, fin);

        Map<String, long[]> acumulado = new TreeMap<>();
        long totalPedidos = 0;
        long totalVentas = 0;
        for (VentaProyeccion venta : consultar(inicio, fin)) {
            if (ESTADO_CANCELADO.equals(venta.getEstado())) {
                continue;
            }
            LocalDate fecha = venta.getFecha().toLocalDate();
            String clave = modo.equals("mes") ? YearMonth.from(fecha).toString() : fecha.toString();
            long[] celda = acumulado.computeIfAbsent(clave, k -> new long[2]);
            celda[0]++;
            celda[1] += venta.getTotal();
            totalPedidos++;
            totalVentas += venta.getTotal();
        }

        List<VentaPeriodoItem> items = new ArrayList<>();
        acumulado.forEach((periodo, celda) -> items.add(new VentaPeriodoItem(periodo, celda[0], celda[1])));
        return new ReportePeriodoResponse(inicio, fin, modo, totalPedidos, totalVentas, items);
    }

    @Transactional(readOnly = true)
    public ReporteEstadoResponse ventasPorEstado(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now();
        LocalDate inicio = desde != null ? desde : fin.minusDays(DIAS_POR_DEFECTO - 1L);
        validarRango(inicio, fin);

        Map<String, long[]> acumulado = new LinkedHashMap<>();
        ESTADOS.forEach(estado -> acumulado.put(estado, new long[2]));

        long totalPedidos = 0;
        long totalVentas = 0;
        for (VentaProyeccion venta : consultar(inicio, fin)) {
            long[] celda = acumulado.computeIfAbsent(venta.getEstado(), k -> new long[2]);
            celda[0]++;
            celda[1] += venta.getTotal();
            totalPedidos++;
            if (!ESTADO_CANCELADO.equals(venta.getEstado())) {
                totalVentas += venta.getTotal();
            }
        }

        List<VentaEstadoItem> items = new ArrayList<>();
        acumulado.forEach((estado, celda) -> items.add(new VentaEstadoItem(estado, celda[0], celda[1])));
        return new ReporteEstadoResponse(inicio, fin, totalPedidos, totalVentas, items);
    }

    private List<VentaProyeccion> consultar(LocalDate desde, LocalDate hasta) {
        // "hasta" es inclusivo: se consulta hasta el inicio del día siguiente.
        return pedidoRepository.findVentasEntre(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        if (ChronoUnit.DAYS.between(desde, hasta) > DIAS_MAXIMOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El rango máximo permitido es de " + DIAS_MAXIMOS + " días");
        }
    }
}
