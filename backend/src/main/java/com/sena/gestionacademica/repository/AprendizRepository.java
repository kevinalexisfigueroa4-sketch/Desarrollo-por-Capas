package com.sena.gestionacademica.repository;

import com.sena.gestionacademica.model.Aprendiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AprendizRepository extends JpaRepository<Aprendiz, Long> {

    Optional<Aprendiz> findByDocumento(String documento);

    Optional<Aprendiz> findByCorreo(String correo);

    boolean existsByDocumento(String documento);

    boolean existsByCorreo(String correo);

    @Query("SELECT a FROM Aprendiz a WHERE " +
           "LOWER(a.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) OR " +
           "LOWER(a.documento) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "ORDER BY a.id ASC")
    List<Aprendiz> buscarPorTexto(@Param("texto") String texto);
}
