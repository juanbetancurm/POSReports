package com.entrenamientospring.fullstackentrenamiento.services;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ClienteService;
import com.entrenamientospring.fullstackentrenamiento.interfaces.ClienteInterface;
import com.entrenamientospring.fullstackentrenamiento.interfaces.FacturaInterface;
import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class ClienteServiceImpl implements ClienteService {

	@Autowired
	private ClienteInterface clienteRepository;

	@Autowired
	private FacturaInterface facturaRepository;

	// Email pattern for validation
	private static final Pattern EMAIL_PATTERN =
			Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

	// Cedula pattern for validation (Colombian format)
	private static final Pattern CEDULA_PATTERN =
			Pattern.compile("^[0-9]{6,10}$");

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> listar() {
		return clienteRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Cliente> listarId(Long id) {
		return clienteRepository.findById(id);
	}

	@Override
	@Transactional
	public Cliente save(Cliente cliente) {
		if (!isValidCliente(cliente)) {
			throw new IllegalArgumentException("Cliente data is not valid");
		}

		// Check for duplicate cedula when creating new cliente
		if (cliente.getId() == null && existsByCedula(cliente.getCedula())) {
			throw new IllegalArgumentException("Ya existe un cliente con esta cédula: " + cliente.getCedula());
		}

		// Check for duplicate cedula when updating cliente
		if (cliente.getId() != null) {
			Optional<Cliente> existingCliente = findByCedula(cliente.getCedula());
			if (existingCliente.isPresent() && !existingCliente.get().getId().equals(cliente.getId())) {
				throw new IllegalArgumentException("Ya existe otro cliente con esta cédula: " + cliente.getCedula());
			}
		}

		return clienteRepository.save(cliente);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!existsById(id)) {
			throw new IllegalArgumentException("Cliente no encontrado con ID: " + id);
		}

		if (!canDeleteCliente(id)) {
			throw new IllegalStateException("No se puede eliminar el cliente porque tiene facturas asociadas");
		}

		clienteRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return clienteRepository.existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Cliente> findByCedula(String cedula) {
		if (cedula == null || cedula.trim().isEmpty()) {
			return Optional.empty();
		}
		return clienteRepository.findByCedula(cedula.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> findByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return List.of();
		}
		return clienteRepository.findByNombreContainingIgnoreCase(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> findByTelefono(String telefono) {
		if (telefono == null || telefono.trim().isEmpty()) {
			return List.of();
		}
		return clienteRepository.findByTelefono(telefono.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByCedula(String cedula) {
		if (cedula == null || cedula.trim().isEmpty()) {
			return false;
		}
		return clienteRepository.existsByCedula(cedula.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Cliente> findByIdWithFacturas(Long id) {
		return clienteRepository.findByIdWithFacturas(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> findByMultipleCriteria(String nombre, String cedula, String telefono) {
		return clienteRepository.findByMultipleCriteria(
				nombre != null && !nombre.trim().isEmpty() ? nombre.trim() : null,
				cedula != null && !cedula.trim().isEmpty() ? cedula.trim() : null,
				telefono != null && !telefono.trim().isEmpty() ? telefono.trim() : null
		);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> findClientesWithMostFacturas() {
		return clienteRepository.findClientesOrderByFacturaCount();
	}

	@Override
	public boolean isValidCliente(Cliente cliente) {
		if (cliente == null) {
			return false;
		}

		// Validate required fields
		if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
			return false;
		}

		if (cliente.getCedula() == null || cliente.getCedula().trim().isEmpty()) {
			return false;
		}

		// Validate cedula format
		if (!isValidCedula(cliente.getCedula())) {
			return false;
		}

		// Validate nombre length
		if (cliente.getNombre().trim().length() < 2 || cliente.getNombre().trim().length() > 100) {
			return false;
		}

		// Validate optional fields if provided
		if (cliente.getDireccion() != null && cliente.getDireccion().length() > 255) {
			return false;
		}

		if (cliente.getTelefono() != null &&
				(!cliente.getTelefono().trim().isEmpty() && cliente.getTelefono().length() > 20)) {
			return false;
		}

		return true;
	}

	@Override
	public boolean isValidCedula(String cedula) {
		if (cedula == null || cedula.trim().isEmpty()) {
			return false;
		}

		String cleanCedula = cedula.trim().replaceAll("[^0-9]", "");
		return CEDULA_PATTERN.matcher(cleanCedula).matches();
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canDeleteCliente(Long id) {
		if (id == null) {
			return false;
		}

		// Check if cliente has any facturas
		Long facturaCount = facturaRepository.countByClienteId(id);
		return facturaCount == null || facturaCount == 0;
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalClientes() {
		return clienteRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Cliente> getTopClientes(int limit) {
		List<Cliente> allClientes = findClientesWithMostFacturas();
		return allClientes.stream()
				.limit(limit)
				.toList();
	}

	// Additional helper methods

	/**
	 * Clean and format cliente data before saving
	 */
	private Cliente cleanClienteData(Cliente cliente) {
		if (cliente.getNombre() != null) {
			cliente.setNombre(cliente.getNombre().trim());
		}

		if (cliente.getCedula() != null) {
			// Remove any non-numeric characters from cedula
			String cleanCedula = cliente.getCedula().trim().replaceAll("[^0-9]", "");
			cliente.setCedula(cleanCedula);
		}

		if (cliente.getDireccion() != null) {
			cliente.setDireccion(cliente.getDireccion().trim().isEmpty() ? null : cliente.getDireccion().trim());
		}

		if (cliente.getTelefono() != null) {
			cliente.setTelefono(cliente.getTelefono().trim().isEmpty() ? null : cliente.getTelefono().trim());
		}

		return cliente;
	}

	/**
	 * Validate phone number format (Colombian format)
	 */
	private boolean isValidPhoneNumber(String telefono) {
		if (telefono == null || telefono.trim().isEmpty()) {
			return true; // Optional field
		}

		String cleanPhone = telefono.trim().replaceAll("[^0-9]", "");
		return cleanPhone.length() >= 7 && cleanPhone.length() <= 10;
	}
}