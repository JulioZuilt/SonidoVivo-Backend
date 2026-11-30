package com.sonidovivo.sonidovivo_api.repository;

import com.sonidovivo.sonidovivo_api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository
        extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoriaId(Long categoriaId);

    List<Producto> findByActivoTrue();

    @Modifying
    @Query(value = "UPDATE producto SET stock = stock - :cantidad WHERE id = :id AND stock >= :cantidad", nativeQuery = true)
    int descontarStockSiDisponible(@Param("id") Long id, @Param("cantidad") int cantidad);
}
