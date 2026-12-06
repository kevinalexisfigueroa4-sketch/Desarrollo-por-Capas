package com.sena.gestionacademica.repository;

import com.sena.gestionacademica.model.Programa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgramaRepository extends JpaRepository<Programa, Long> {

    Optional<Programa> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("SELECT p FROM Programa p WHERE " +
           "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(p.nivel) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY p.id ASC")
    List<Programa> buscarPorTexto(@Param("texto") String texto);
}
