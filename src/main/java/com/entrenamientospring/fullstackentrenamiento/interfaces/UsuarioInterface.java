package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioInterface extends JpaRepository<Usuario, Long> {

	// Find usuario by email
	Optional<Usuario> findByEmail(String email);

	// Find usuario by nombre
	Optional<Usuario> findByNombre(String nombre);

	// Find usuarios by rol
	List<Usuario> findByRol(String rol);

	// Check if email exists
	boolean existsByEmail(String email);

	// Check if nombre exists
	boolean existsByNombre(String nombre);

	// Find usuarios by nombre containing (case insensitive)
	List<Usuario> findByNombreContainingIgnoreCase(String nombre);

	// Find usuarios by email containing (case insensitive)
	List<Usuario> findByEmailContainingIgnoreCase(String email);

	// Custom query to search usuarios by multiple criteria
	@Query("SELECT u FROM Usuario u WHERE " +
			"(:nombre IS NULL OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
			"(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
			"(:rol IS NULL OR u.rol = :rol)")
	List<Usuario> findByMultipleCriteria(@Param("nombre") String nombre,
										 @Param("email") String email,
										 @Param("rol") String rol);

	// Get all administrators
	@Query("SELECT u FROM Usuario u WHERE u.rol = 'Administrador'")
	List<Usuario> findAllAdministrators();

	// Count usuarios by rol
	@Query("SELECT COUNT(u) FROM Usuario u WHERE u.rol = :rol")
	Long countByRol(@Param("rol") String rol);
}