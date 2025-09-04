package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.UsuarioService;
import com.entrenamientospring.fullstackentrenamiento.models.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

	@Autowired
	private UsuarioService usuarioService;

	/**
	 * List all usuarios
	 */
	@GetMapping("/listar")
	public String listar(Model model) {
		try {
			List<Usuario> usuarios = usuarioService.listar();
			model.addAttribute("usuarios", usuarios);
			model.addAttribute("titulo", "Lista de Usuarios");

			return "Usuario/listar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar la lista de usuarios: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show form to create new usuario
	 */
	@GetMapping("/insertar")
	public String mostrarFormularioInsertar(Model model) {
		model.addAttribute("usuario", new Usuario());
		model.addAttribute("titulo", "Crear Nuevo Usuario");
		model.addAttribute("accion", "Crear");
		model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});

		return "Usuario/Usuario-insertar";
	}

	/**
	 * Save new usuario
	 */
	@PostMapping("/insertar")
	public String guardarUsuario(@Valid @ModelAttribute Usuario usuario,
								 BindingResult result,
								 Model model,
								 RedirectAttributes redirectAttributes) {

		// Check for validation errors
		if (result.hasErrors()) {
			model.addAttribute("titulo", "Crear Nuevo Usuario");
			model.addAttribute("accion", "Crear");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
			return "Usuario/Usuario-insertar";
		}

		try {
			// Additional business validation
			if (usuarioService.existsByEmail(usuario.getEmail())) {
				result.rejectValue("email", "error.usuario", "Ya existe un usuario con este email");
				model.addAttribute("titulo", "Crear Nuevo Usuario");
				model.addAttribute("accion", "Crear");
				model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
				return "Usuario/Usuario-insertar";
			}

			if (usuarioService.existsByNombre(usuario.getNombre())) {
				result.rejectValue("nombre", "error.usuario", "Ya existe un usuario con este nombre");
				model.addAttribute("titulo", "Crear Nuevo Usuario");
				model.addAttribute("accion", "Crear");
				model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
				return "Usuario/Usuario-insertar";
			}

			usuarioService.save(usuario);
			redirectAttributes.addFlashAttribute("mensaje", "Usuario creado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/usuarios/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Usuario");
			model.addAttribute("accion", "Crear");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
			return "Usuario/Usuario-insertar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al guardar el usuario: " + e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Usuario");
			model.addAttribute("accion", "Crear");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
			return "Usuario/Usuario-insertar";
		}
	}

	/**
	 * Show form to edit usuario
	 */
	@GetMapping("/actualizar/{id}")
	public String mostrarFormularioActualizar(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Usuario> usuario = usuarioService.listarId(id);

			if (usuario.isEmpty()) {
				model.addAttribute("error", "Usuario no encontrado");
				return "error/error";
			}

			// Create a copy without password for security
			Usuario usuarioParaEditar = new Usuario();
			usuarioParaEditar.setId(usuario.get().getId());
			usuarioParaEditar.setNombre(usuario.get().getNombre());
			usuarioParaEditar.setEmail(usuario.get().getEmail());
			usuarioParaEditar.setRol(usuario.get().getRol());

			model.addAttribute("usuario", usuarioParaEditar);
			model.addAttribute("titulo", "Actualizar Usuario");
			model.addAttribute("accion", "Actualizar");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});

			return "Usuario/actualizar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el usuario: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Update usuario
	 */
	@PostMapping("/actualizar/{id}")
	public String actualizarUsuario(@PathVariable("id") Long id,
									@Valid @ModelAttribute Usuario usuario,
									BindingResult result,
									Model model,
									RedirectAttributes redirectAttributes) {

		// Set the ID to ensure we're updating the correct usuario
		usuario.setId(id);

		try {
			// Get current usuario to preserve password
			Optional<Usuario> usuarioActual = usuarioService.listarId(id);
			if (usuarioActual.isEmpty()) {
				model.addAttribute("error", "Usuario no encontrado");
				return "error/error";
			}

			// Preserve the current password
			usuario.setPassword(usuarioActual.get().getPassword());

			// Check for validation errors
			if (result.hasErrors()) {
				model.addAttribute("titulo", "Actualizar Usuario");
				model.addAttribute("accion", "Actualizar");
				model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
				return "Usuario/actualizar";
			}

			// Check if email belongs to another usuario
			Optional<Usuario> existingByEmail = usuarioService.findByEmail(usuario.getEmail());
			if (existingByEmail.isPresent() && !existingByEmail.get().getId().equals(id)) {
				result.rejectValue("email", "error.usuario", "Ya existe otro usuario con este email");
				model.addAttribute("titulo", "Actualizar Usuario");
				model.addAttribute("accion", "Actualizar");
				model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
				return "Usuario/actualizar";
			}

			// Check if nombre belongs to another usuario
			Optional<Usuario> existingByNombre = usuarioService.findByNombre(usuario.getNombre());
			if (existingByNombre.isPresent() && !existingByNombre.get().getId().equals(id)) {
				result.rejectValue("nombre", "error.usuario", "Ya existe otro usuario con este nombre");
				model.addAttribute("titulo", "Actualizar Usuario");
				model.addAttribute("accion", "Actualizar");
				model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
				return "Usuario/actualizar";
			}

			usuarioService.save(usuario);
			redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/usuarios/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Actualizar Usuario");
			model.addAttribute("accion", "Actualizar");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
			return "Usuario/actualizar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al actualizar el usuario: " + e.getMessage());
			model.addAttribute("titulo", "Actualizar Usuario");
			model.addAttribute("accion", "Actualizar");
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});
			return "Usuario/actualizar";
		}
	}

	/**
	 * Delete usuario
	 */
	@GetMapping("/eliminar/{id}")
	public String eliminarUsuario(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!usuarioService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Usuario no encontrado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/usuarios/listar";
			}

			if (!usuarioService.canDeleteUsuario(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede eliminar el último usuario administrador");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/usuarios/listar";
			}

			usuarioService.delete(id);
			redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el usuario: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/usuarios/listar";
	}

	/**
	 * View usuario details
	 */
	@GetMapping("/ver/{id}")
	public String verUsuario(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Usuario> usuario = usuarioService.listarId(id);

			if (usuario.isEmpty()) {
				model.addAttribute("error", "Usuario no encontrado");
				return "error/error";
			}

			model.addAttribute("usuario", usuario.get());
			model.addAttribute("titulo", "Detalles del Usuario");

			return "Usuario/ver";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los detalles del usuario: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Change password form
	 */
	@GetMapping("/cambiar-password/{id}")
	public String mostrarFormularioCambiarPassword(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Usuario> usuario = usuarioService.listarId(id);

			if (usuario.isEmpty()) {
				model.addAttribute("error", "Usuario no encontrado");
				return "error/error";
			}

			model.addAttribute("usuario", usuario.get());
			model.addAttribute("titulo", "Cambiar Contraseña - " + usuario.get().getNombre());

			return "Usuario/cambiar-password";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el usuario: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Change password
	 */
	@PostMapping("/cambiar-password/{id}")
	public String cambiarPassword(@PathVariable("id") Long id,
								  @RequestParam("nuevaPassword") String nuevaPassword,
								  @RequestParam("confirmarPassword") String confirmarPassword,
								  Model model,
								  RedirectAttributes redirectAttributes) {
		try {
			if (!nuevaPassword.equals(confirmarPassword)) {
				Optional<Usuario> usuario = usuarioService.listarId(id);
				model.addAttribute("usuario", usuario.orElse(new Usuario()));
				model.addAttribute("error", "Las contraseñas no coinciden");
				model.addAttribute("titulo", "Cambiar Contraseña");
				return "Usuario/cambiar-password";
			}

			if (nuevaPassword.length() < 6) {
				Optional<Usuario> usuario = usuarioService.listarId(id);
				model.addAttribute("usuario", usuario.orElse(new Usuario()));
				model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres");
				model.addAttribute("titulo", "Cambiar Contraseña");
				return "Usuario/cambiar-password";
			}

			usuarioService.changePassword(id, nuevaPassword);
			redirectAttributes.addFlashAttribute("mensaje", "Contraseña cambiada exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/usuarios/listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cambiar la contraseña: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/usuarios/cambiar-password/" + id;
		}
	}

	/**
	 * Change role
	 */
	@PostMapping("/cambiar-rol/{id}")
	public String cambiarRol(@PathVariable("id") Long id,
							 @RequestParam("nuevoRol") String nuevoRol,
							 RedirectAttributes redirectAttributes) {
		try {
			usuarioService.changeRole(id, nuevoRol);
			redirectAttributes.addFlashAttribute("mensaje", "Rol cambiado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		} catch (IllegalStateException e) {
			redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cambiar el rol: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/usuarios/listar";
	}

	/**
	 * Search usuarios
	 */
	@GetMapping("/buscar")
	public String buscarUsuarios(@RequestParam(value = "nombre", required = false) String nombre,
								 @RequestParam(value = "email", required = false) String email,
								 @RequestParam(value = "rol", required = false) String rol,
								 Model model) {
		try {
			List<Usuario> usuarios;

			// If no search parameters, show all
			if ((nombre == null || nombre.trim().isEmpty()) &&
					(email == null || email.trim().isEmpty()) &&
					(rol == null || rol.trim().isEmpty())) {
				usuarios = usuarioService.listar();
			} else {
				usuarios = usuarioService.findByMultipleCriteria(nombre, email, rol);
			}

			model.addAttribute("usuarios", usuarios);
			model.addAttribute("titulo", "Resultados de Búsqueda - Usuarios");
			model.addAttribute("nombre", nombre);
			model.addAttribute("email", email);
			model.addAttribute("rol", rol);
			model.addAttribute("roles", new String[]{"Administrador", "Usuario", "Moderador"});

			return "Usuario/listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error en la búsqueda: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * API endpoint to check if email exists (for AJAX validation)
	 */
	@GetMapping("/api/existe-email/{email}")
	@ResponseBody
	public boolean existsByEmail(@PathVariable("email") String email) {
		return usuarioService.existsByEmail(email);
	}

	/**
	 * API endpoint to check if nombre exists (for AJAX validation)
	 */
	@GetMapping("/api/existe-nombre/{nombre}")
	@ResponseBody
	public boolean existsByNombre(@PathVariable("nombre") String nombre) {
		return usuarioService.existsByNombre(nombre);
	}

	/**
	 * Show administrators only
	 */
	@GetMapping("/administradores")
	public String mostrarAdministradores(Model model) {
		try {
			List<Usuario> administradores = usuarioService.findAllAdministrators();

			model.addAttribute("usuarios", administradores);
			model.addAttribute("titulo", "Lista de Administradores");
			model.addAttribute("filtroActivo", "Administrador");

			return "Usuario/listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los administradores: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Get usuarios statistics
	 */
	@GetMapping("/estadisticas")
	public String estadisticas(Model model) {
		try {
			long totalUsuarios = usuarioService.getTotalUsuarios();
			long totalAdministradores = usuarioService.getTotalUsuariosByRol("Administrador");
			long totalUsuariosRegulares = usuarioService.getTotalUsuariosByRol("Usuario");
			long totalModeradores = usuarioService.getTotalUsuariosByRol("Moderador");
			List<Usuario> usuariosRecientes = usuarioService.getRecentUsuarios(5);

			model.addAttribute("totalUsuarios", totalUsuarios);
			model.addAttribute("totalAdministradores", totalAdministradores);
			model.addAttribute("totalUsuariosRegulares", totalUsuariosRegulares);
			model.addAttribute("totalModeradores", totalModeradores);
			model.addAttribute("usuariosRecientes", usuariosRecientes);
			model.addAttribute("titulo", "Estadísticas de Usuarios");

			return "Usuario/estadisticas";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Redirect to main usuario page
	 */
	@GetMapping("")
	public String redirectToList() {
		return "redirect:/usuarios/listar";
	}

	@GetMapping("/")
	public String redirectToListSlash() {
		return "redirect:/usuarios/listar";
	}
}