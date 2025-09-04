package com.entrenamientospring.fullstackentrenamiento.services;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.UsuarioService;
import com.entrenamientospring.fullstackentrenamiento.interfaces.UsuarioInterface;
import com.entrenamientospring.fullstackentrenamiento.models.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UsuarioServiceImpl implements UsuarioService {

	@Autowired
	private UsuarioInterface usuarioRepository;

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	// Email pattern for validation
	private static final Pattern EMAIL_PATTERN =
			Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

	// Password pattern - at least 6 characters
	private static final Pattern PASSWORD_PATTERN =
			Pattern.compile("^.{6,}$");

	// Valid roles
	private static final String[] VALID_ROLES = {"Administrador", "Usuario", "Moderador"};

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> listar() {
		return usuarioRepository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> listarId(Long id) {
		return usuarioRepository.findById(id);
	}

	@Override
	@Transactional
	public Usuario save(Usuario usuario) {
		if (!isValidUsuario(usuario)) {
			throw new IllegalArgumentException("Usuario data is not valid");
		}

		// Clean data before saving
		usuario = cleanUsuarioData(usuario);

		// Check for duplicate email when creating new usuario
		if (usuario.getId() == null && existsByEmail(usuario.getEmail())) {
			throw new IllegalArgumentException("Ya existe un usuario con este email: " + usuario.getEmail());
		}

		// Check for duplicate nombre when creating new usuario
		if (usuario.getId() == null && existsByNombre(usuario.getNombre())) {
			throw new IllegalArgumentException("Ya existe un usuario con este nombre: " + usuario.getNombre());
		}

		// Check for duplicates when updating usuario
		if (usuario.getId() != null) {
			// Check email uniqueness
			Optional<Usuario> existingByEmail = findByEmail(usuario.getEmail());
			if (existingByEmail.isPresent() && !existingByEmail.get().getId().equals(usuario.getId())) {
				throw new IllegalArgumentException("Ya existe otro usuario con este email: " + usuario.getEmail());
			}

			// Check nombre uniqueness
			Optional<Usuario> existingByNombre = findByNombre(usuario.getNombre());
			if (existingByNombre.isPresent() && !existingByNombre.get().getId().equals(usuario.getId())) {
				throw new IllegalArgumentException("Ya existe otro usuario con este nombre: " + usuario.getNombre());
			}
		}

		// Encrypt password if it's not already encrypted (for new usuarios or password changes)
		if (usuario.getId() == null || !usuario.getPassword().startsWith("$2a$")) {
			usuario.setPassword(encryptPassword(usuario.getPassword()));
		}

		// Set default role if not provided
		if (usuario.getRol() == null || usuario.getRol().trim().isEmpty()) {
			usuario.setRol("Administrador");
		}

		return usuarioRepository.save(usuario);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		if (!existsById(id)) {
			throw new IllegalArgumentException("Usuario no encontrado con ID: " + id);
		}

		if (!canDeleteUsuario(id)) {
			throw new IllegalStateException("No se puede eliminar el último usuario administrador del sistema");
		}

		usuarioRepository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsById(Long id) {
		return usuarioRepository.existsById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> findByEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			return Optional.empty();
		}
		return usuarioRepository.findByEmail(email.trim().toLowerCase());
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Usuario> findByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return Optional.empty();
		}
		return usuarioRepository.findByNombre(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean authenticate(String email, String password) {
		if (email == null || password == null) {
			return false;
		}

		Optional<Usuario> usuario = findByEmail(email);
		if (usuario.isEmpty()) {
			return false;
		}

		return verifyPassword(password, usuario.get().getPassword());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			return false;
		}
		return usuarioRepository.existsByEmail(email.trim().toLowerCase());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return false;
		}
		return usuarioRepository.existsByNombre(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findByRol(String rol) {
		if (rol == null || rol.trim().isEmpty()) {
			return List.of();
		}
		return usuarioRepository.findByRol(rol.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findAllAdministrators() {
		return usuarioRepository.findAllAdministrators();
	}

	@Override
	@Transactional(readOnly = true)
	public boolean isAdmin(Long userId) {
		if (userId == null) {
			return false;
		}

		Optional<Usuario> usuario = listarId(userId);
		return usuario.isPresent() && usuario.get().isAdmin();
	}

	@Override
	@Transactional
	public void changeRole(Long userId, String newRole) {
		if (userId == null || newRole == null || newRole.trim().isEmpty()) {
			throw new IllegalArgumentException("User ID and role are required");
		}

		String cleanRole = newRole.trim();
		boolean isValidRole = false;
		for (String role : VALID_ROLES) {
			if (role.equals(cleanRole)) {
				isValidRole = true;
				break;
			}
		}

		if (!isValidRole) {
			throw new IllegalArgumentException("Rol inválido: " + cleanRole);
		}

		Optional<Usuario> optionalUsuario = listarId(userId);
		if (optionalUsuario.isEmpty()) {
			throw new IllegalArgumentException("Usuario no encontrado con ID: " + userId);
		}

		Usuario usuario = optionalUsuario.get();

		// Check if trying to remove admin role from last admin
		if (usuario.isAdmin() && !cleanRole.equals("Administrador")) {
			long adminCount = getTotalUsuariosByRol("Administrador");
			if (adminCount <= 1) {
				throw new IllegalStateException("No se puede cambiar el rol del último administrador");
			}
		}

		usuario.setRol(cleanRole);
		save(usuario);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findByNombreContaining(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return List.of();
		}
		return usuarioRepository.findByNombreContainingIgnoreCase(nombre.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findByEmailContaining(String email) {
		if (email == null || email.trim().isEmpty()) {
			return List.of();
		}
		return usuarioRepository.findByEmailContainingIgnoreCase(email.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> findByMultipleCriteria(String nombre, String email, String rol) {
		return usuarioRepository.findByMultipleCriteria(
				nombre != null && !nombre.trim().isEmpty() ? nombre.trim() : null,
				email != null && !email.trim().isEmpty() ? email.trim() : null,
				rol != null && !rol.trim().isEmpty() ? rol.trim() : null
		);
	}

	@Override
	public String encryptPassword(String rawPassword) {
		if (rawPassword == null || rawPassword.trim().isEmpty()) {
			throw new IllegalArgumentException("Password cannot be null or empty");
		}
		return passwordEncoder.encode(rawPassword);
	}

	@Override
	public boolean verifyPassword(String rawPassword, String encodedPassword) {
		if (rawPassword == null || encodedPassword == null) {
			return false;
		}
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}

	@Override
	@Transactional
	public void changePassword(Long userId, String newPassword) {
		if (userId == null || newPassword == null) {
			throw new IllegalArgumentException("User ID and new password are required");
		}

		if (!isValidPassword(newPassword)) {
			throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
		}

		Optional<Usuario> optionalUsuario = listarId(userId);
		if (optionalUsuario.isEmpty()) {
			throw new IllegalArgumentException("Usuario no encontrado con ID: " + userId);
		}

		Usuario usuario = optionalUsuario.get();
		usuario.setPassword(encryptPassword(newPassword));
		usuarioRepository.save(usuario);
	}

	@Override
	public boolean isValidUsuario(Usuario usuario) {
		if (usuario == null) {
			return false;
		}

		// Validate required fields
		if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
			return false;
		}

		if (usuario.getEmail() == null || !isValidEmail(usuario.getEmail())) {
			return false;
		}

		if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
			return false;
		}

		// Validate password only for new usuarios or if password is not encrypted
		if (usuario.getId() == null || !usuario.getPassword().startsWith("$2a$")) {
			if (!isValidPassword(usuario.getPassword())) {
				return false;
			}
		}

		// Validate field lengths
		if (usuario.getNombre().trim().length() < 2 || usuario.getNombre().trim().length() > 100) {
			return false;
		}

		// Validate role if provided
		if (usuario.getRol() != null) {
			boolean validRole = false;
			for (String role : VALID_ROLES) {
				if (role.equals(usuario.getRol().trim())) {
					validRole = true;
					break;
				}
			}
			if (!validRole) {
				return false;
			}
		}

		return true;
	}

	@Override
	public boolean isValidEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			return false;
		}

		String cleanEmail = email.trim().toLowerCase();
		return EMAIL_PATTERN.matcher(cleanEmail).matches() && cleanEmail.length() <= 100;
	}

	@Override
	public boolean isValidPassword(String password) {
		if (password == null) {
			return false;
		}
		return PASSWORD_PATTERN.matcher(password).matches() && password.length() <= 255;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean canDeleteUsuario(Long id) {
		if (id == null) {
			return false;
		}

		Optional<Usuario> usuario = listarId(id);
		if (usuario.isEmpty()) {
			return false;
		}

		// Cannot delete if it's the last administrator
		if (usuario.get().isAdmin()) {
			long adminCount = getTotalUsuariosByRol("Administrador");
			return adminCount > 1;
		}

		return true;
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalUsuarios() {
		return usuarioRepository.count();
	}

	@Override
	@Transactional(readOnly = true)
	public long getTotalUsuariosByRol(String rol) {
		if (rol == null || rol.trim().isEmpty()) {
			return 0;
		}

		Long count = usuarioRepository.countByRol(rol.trim());
		return count != null ? count : 0;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Usuario> getRecentUsuarios(int limit) {
		if (limit <= 0) {
			limit = 10;
		}

		List<Usuario> allUsuarios = listar();
		return allUsuarios.stream()
				.limit(limit)
				.toList();
	}

	// Additional helper methods

	/**
	 * Clean and format usuario data before saving
	 */
	private Usuario cleanUsuarioData(Usuario usuario) {
		if (usuario.getNombre() != null) {
			usuario.setNombre(usuario.getNombre().trim());
		}

		if (usuario.getEmail() != null) {
			usuario.setEmail(usuario.getEmail().trim().toLowerCase());
		}

		if (usuario.getRol() != null) {
			usuario.setRol(usuario.getRol().trim());
		}

		return usuario;
	}

	/**
	 * Create default admin user if none exists
	 */
	@Transactional
	public void createDefaultAdminIfNeeded() {
		if (getTotalUsuarios() == 0) {
			Usuario admin = new Usuario();
			admin.setNombre("admin");
			admin.setEmail("admin@inventario.com");
			admin.setPassword("12345");
			admin.setRol("Administrador");

			save(admin);
		}
	}

	/**
	 * Validate role string
	 */
	private boolean isValidRole(String rol) {
		if (rol == null || rol.trim().isEmpty()) {
			return false;
		}

		for (String validRole : VALID_ROLES) {
			if (validRole.equals(rol.trim())) {
				return true;
			}
		}
		return false;
	}
}