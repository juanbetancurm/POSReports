package com.entrenamientospring.fullstackentrenamiento.interfaceService;

import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteService {

	// Basic CRUD operations
	List<Cliente> listar();
	Optional<Cliente> listarId(Long id);
	Cliente save(Cliente cliente);
	void delete(Long id);
	boolean existsById(Long id);

	// Business operations
	Optional<Cliente> findByCedula(String cedula);
	List<Cliente> findByNombre(String nombre);
	List<Cliente> findByTelefono(String telefono);
	boolean existsByCedula(String cedula);

	// Advanced operations
	Optional<Cliente> findByIdWithFacturas(Long id);
	List<Cliente> findByMultipleCriteria(String nombre, String cedula, String telefono);
	List<Cliente> findClientesWithMostFacturas();

	// Validation methods
	boolean isValidCliente(Cliente cliente);
	boolean isValidCedula(String cedula);
	boolean canDeleteCliente(Long id);

	// Statistics
	long getTotalClientes();
	List<Cliente> getTopClientes(int limit);
}