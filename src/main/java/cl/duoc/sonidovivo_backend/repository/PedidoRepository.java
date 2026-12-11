package cl.duoc.sonidovivo_backend.repository;

import cl.duoc.sonidovivo_backend.model.Pedido;
import cl.duoc.sonidovivo_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioOrderByFechaCreacionDesc(Usuario usuario);
    List<Pedido> findAllByOrderByFechaCreacionDesc();

    // Rango semiabierto [desde, hasta): permite incluir el día completo de "hasta" usando el día siguiente.
    @Query("select p.fechaCreacion as fecha, p.estado as estado, p.total as total "
            + "from Pedido p where p.fechaCreacion >= :desde and p.fechaCreacion < :hasta")
    List<VentaProyeccion> findVentasEntre(@Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta);
}
