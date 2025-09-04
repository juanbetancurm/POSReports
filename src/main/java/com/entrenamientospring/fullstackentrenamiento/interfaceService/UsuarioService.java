package com.entrenamientospring.fullstackentrenamiento.interfaceService;

import com.entrenamientospring.fullstackentrenamiento.models.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {

	// Basic CRUD operations
	List<Usuario> listar();
	Optional<Usuario> listarId(Long id);
	Usuario save(Usuario usuario);
	void delete(Long id);
	boolean existsById(Long id);

	// Authentication and authorization
	Optional<Usuario> findByEmail(String email);
	Optional<Usuario> findByNombre(String nombre);
	boolean authenticate(String email, String password);
	boolean existsByEmail(String email);
	boolean existsByNombre(String nombre);

	void createDefaultAdminIfNeeded();

	// Role management
	List<Usuario> findByRol(String rol);
	List<Usuario> findAllAdministrators();
	boolean isAdmin(Long userId);
	void changeRole(Long userId, String newRole);

	// Search operations
	List<Usuario> findByNombreContaining(String nombre);
	List<Usuario> findByEmailContaining(String email);
	List<Usuario> findByMultipleCriteria(String nombre, String email, String rol);

	// Password management
	String encryptPassword(String rawPassword);
	boolean verifyPassword(String rawPassword, String encodedPassword);
	void changePassword(Long userId, String newPassword);

	// Validation methods
	boolean isValidUsuario(Usuario usuario);
	boolean isValidEmail(String email);
	boolean isValidPassword(String password);
	boolean canDeleteUsuario(Long id);

	// Statistics
	long getTotalUsuarios();
	long getTotalUsuariosByRol(String rol);
	List<Usuario> getRecentUsuarios(int limit);
}