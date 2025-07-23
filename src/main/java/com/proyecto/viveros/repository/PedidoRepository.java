package com.proyecto.viveros.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.viveros.model.PedidoModel;

public interface PedidoRepository extends JpaRepository<PedidoModel, Long> {

    List<PedidoModel> findByUsuarioId(Long usuarioId);
    List<PedidoModel> findByVistoPorAdminFalse();
    List<PedidoModel> findByUsuarioIdAndEstado(Long usuarioId, String estado);
    List<PedidoModel> findByCuponAplicadoAndEstado(String cuponAplicado, String estado);

    // NUEVOS MÉTODOS PARA EMPLEADO
    List<PedidoModel> findByEmpleadoAsignadoIdAndEstado(Long empleadoId, String estado);
    List<PedidoModel> findByEmpleadoAsignadoId(Long empleadoId);
    List<PedidoModel> findByEmpleadoAsignadoIdIsNullAndEstado(String estado);
}
