package com.entrenamientospring.fullstackentrenamiento.interfaces;

import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteInterface extends JpaRepository<Cliente, Long> {

	// Find cliente by cedula
	Optional<Cliente> findByCedula(String cedula);

	// Find clientes by nombre containing (case insensitive)
	List<Cliente> findByNombreContainingIgnoreCase(String nombre);

	// Find clientes by telefono
	List<Cliente> findByTelefono(String telefono);

	// Check if cedula exists
	boolean existsByCedula(String cedula);

	// Custom query to find clientes with facturas
	@Query("SELECT DISTINCT c FROM Cliente c LEFT JOIN FETCH c.facturas WHERE c.id = :id")
	Optional<Cliente> findByIdWithFacturas(@Param("id") Long id);

	// Custom query to search clientes by multiple criteria
	@Query("SELECT c FROM Cliente c WHERE " +
			"(:nombre IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
			"(:cedula IS NULL OR c.cedula = :cedula) AND " +
			"(:telefono IS NULL OR c.telefono = :telefono)")
	List<Cliente> findByMultipleCriteria(@Param("nombre") String nombre,
										 @Param("cedula") String cedula,
										 @Param("telefono") String telefono);

	// Get clientes with most facturas
	@Query("SELECT c FROM Cliente c LEFT JOIN c.facturas f GROUP BY c ORDER BY COUNT(f) DESC")
	List<Cliente> findClientesOrderByFacturaCount();
}