package cl.duoc.sonidovivo_backend.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.duoc.sonidovivo_backend.model.Pedido;
import cl.duoc.sonidovivo_backend.model.Usuario;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioOrderByFechaCreacionDesc(Usuario usuario);
    List<Pedido> findAllByOrderByFechaCreacionDesc();

    List<Pedido> findByEstadoIgnoreCaseOrderByFechaCreacionDesc(String estado);
    List<Pedido> findByUsuarioAndEstadoIgnoreCaseOrderByFechaCreacionDesc(Usuario usuario, String estado);

    // Rango semiabierto [desde, hasta): permite incluir el día completo de "hasta" usando el día siguiente.
    @Query("select p.fechaCreacion as fecha, p.estado as estado, p.total as total "
            + "from Pedido p where p.fechaCreacion >= :desde and p.fechaCreacion < :hasta")
    List<VentaProyeccion> findVentasEntre(@Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta);
}
