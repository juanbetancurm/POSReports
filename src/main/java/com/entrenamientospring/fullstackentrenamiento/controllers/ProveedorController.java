package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProveedorService;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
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
@RequestMapping("/proveedores")
public class ProveedorController {

	@Autowired
	private ProveedorService proveedorService;

	/**
	 * List all proveedores
	 */
	@GetMapping("/listar")
	public String listar(Model model) {
		try {
			List<Proveedor> proveedores = proveedorService.listar();
			model.addAttribute("proveedores", proveedores);
			model.addAttribute("titulo", "Lista de Proveedores");

			return "Proveedor/proveedor-listar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar la lista de proveedores: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show form to create new proveedor
	 */
	@GetMapping("/insertar")
	public String mostrarFormularioInsertar(Model model) {
		model.addAttribute("proveedor", new Proveedor());
		model.addAttribute("titulo", "Crear Nuevo Proveedor");
		model.addAttribute("accion", "Crear");

		return "Proveedor/proveedor-insertar";
	}

	/**
	 * Save new proveedor
	 */
	@PostMapping("/insertar")
	public String guardarProveedor(@Valid @ModelAttribute Proveedor proveedor,
								   BindingResult result,
								   Model model,
								   RedirectAttributes redirectAttributes) {

		// Check for validation errors
		if (result.hasErrors()) {
			model.addAttribute("titulo", "Crear Nuevo Proveedor");
			model.addAttribute("accion", "Crear");
			return "Proveedor/proveedor-insertar";
		}

		try {
			// Additional business validation
			if (proveedorService.existsByNombre(proveedor.getNombre())) {
				result.rejectValue("nombre", "error.proveedor", "Ya existe un proveedor con este nombre");
				model.addAttribute("titulo", "Crear Nuevo Proveedor");
				model.addAttribute("accion", "Crear");
				return "Proveedor/proveedor-insertar";
			}

			proveedorService.save(proveedor);
			redirectAttributes.addFlashAttribute("mensaje", "Proveedor creado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/proveedores/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Proveedor");
			model.addAttribute("accion", "Crear");
			return "Proveedor/proveedor-insertar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al guardar el proveedor: " + e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Proveedor");
			model.addAttribute("accion", "Crear");
			return "Proveedor/proveedor-insertar";
		}
	}

	/**
	 * Show form to edit proveedor
	 */
	@GetMapping("/actualizar/{id}")
	public String mostrarFormularioActualizar(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Proveedor> proveedor = proveedorService.listarId(id);

			if (proveedor.isEmpty()) {
				model.addAttribute("error", "Proveedor no encontrado");
				return "error/error";
			}

			model.addAttribute("proveedor", proveedor.get());
			model.addAttribute("titulo", "Actualizar Proveedor");
			model.addAttribute("accion", "Actualizar");

			return "Proveedor/proveedor-actualizar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el proveedor: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Update proveedor
	 */
	@PostMapping("/actualizar/{id}")
	public String actualizarProveedor(@PathVariable("id") Long id,
									  @Valid @ModelAttribute Proveedor proveedor,
									  BindingResult result,
									  Model model,
									  RedirectAttributes redirectAttributes) {

		// Set the ID to ensure we're updating the correct proveedor
		proveedor.setId(id);

		// Check for validation errors
		if (result.hasErrors()) {
			model.addAttribute("titulo", "Actualizar Proveedor");
			model.addAttribute("accion", "Actualizar");
			return "Proveedor/proveedor-actualizar";
		}

		try {
			// Check if nombre belongs to another proveedor
			Optional<Proveedor> existingProveedor = proveedorService.findByNombre(proveedor.getNombre());
			if (existingProveedor.isPresent() && !existingProveedor.get().getId().equals(id)) {
				result.rejectValue("nombre", "error.proveedor", "Ya existe otro proveedor con este nombre");
				model.addAttribute("titulo", "Actualizar Proveedor");
				model.addAttribute("accion", "Actualizar");
				return "Proveedor/proveedor-actualizar";
			}

			proveedorService.save(proveedor);
			redirectAttributes.addFlashAttribute("mensaje", "Proveedor actualizado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/proveedores/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Actualizar Proveedor");
			model.addAttribute("accion", "Actualizar");
			return "Proveedor/proveedor-actualizar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al actualizar el proveedor: " + e.getMessage());
			model.addAttribute("titulo", "Actualizar Proveedor");
			model.addAttribute("accion", "Actualizar");
			return "Proveedor/proveedor-actualizar";
		}
	}

	/**
	 * Delete proveedor
	 */
	@GetMapping("/eliminar/{id}")
	public String eliminarProveedor(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!proveedorService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Proveedor no encontrado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/proveedores/listar";
			}

			if (!proveedorService.canDeleteProveedor(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede eliminar el proveedor porque tiene productos asociados");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/proveedores/listar";
			}

			proveedorService.delete(id);
			redirectAttributes.addFlashAttribute("mensaje", "Proveedor eliminado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el proveedor: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/proveedores/listar";
	}

	/**
	 * View proveedor details
	 */
	@GetMapping("/ver/{id}")
	public String verProveedor(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Proveedor> proveedor = proveedorService.findByIdWithProductos(id);

			if (proveedor.isEmpty()) {
				model.addAttribute("error", "Proveedor no encontrado");
				return "error/error";
			}

			long cantidadProductos = proveedorService.getProductCountByProveedor(id);

			model.addAttribute("proveedor", proveedor.get());
			model.addAttribute("cantidadProductos", cantidadProductos);
			model.addAttribute("titulo", "Detalles del Proveedor");

			return "Proveedor/ver";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los detalles del proveedor: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Search proveedores
	 */
	@GetMapping("/buscar")
	public String buscarProveedores(@RequestParam(value = "nombre", required = false) String nombre,
									@RequestParam(value = "celular", required = false) String celular,
									@RequestParam(value = "direccion", required = false) String direccion,
									Model model) {
		try {
			List<Proveedor> proveedores;

			// If no search parameters, show all
			if ((nombre == null || nombre.trim().isEmpty()) &&
					(celular == null || celular.trim().isEmpty()) &&
					(direccion == null || direccion.trim().isEmpty())) {
				proveedores = proveedorService.listar();
			} else {
				proveedores = proveedorService.findByMultipleCriteria(nombre, celular, direccion);
			}

			model.addAttribute("proveedores", proveedores);
			model.addAttribute("titulo", "Resultados de Búsqueda - Proveedores");
			model.addAttribute("nombre", nombre);
			model.addAttribute("celular", celular);
			model.addAttribute("direccion", direccion);

			return "Proveedor/proveedor-listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error en la búsqueda: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * API endpoint to get proveedor by nombre (for AJAX calls)
	 */
	@GetMapping("/api/por-nombre/{nombre}")
	@ResponseBody
	public Proveedor getProveedorByNombre(@PathVariable("nombre") String nombre) {
		Optional<Proveedor> proveedor = proveedorService.findByNombre(nombre);
		return proveedor.orElse(null);
	}

	/**
	 * API endpoint to check if nombre exists (for AJAX validation)
	 */
	@GetMapping("/api/existe-nombre/{nombre}")
	@ResponseBody
	public boolean existsByNombre(@PathVariable("nombre") String nombre) {
		return proveedorService.existsByNombre(nombre);
	}

	/**
	 * API endpoint to get all proveedores (for dropdowns)
	 */
	@GetMapping("/api/todos")
	@ResponseBody
	public List<Proveedor> getAllProveedores() {
		return proveedorService.listar();
	}

	/**
	 * API endpoint to get proveedores with active products
	 */
	@GetMapping("/api/con-productos-activos")
	@ResponseBody
	public List<Proveedor> getProveedoresWithActiveProducts() {
		return proveedorService.findProveedoresWithActiveProductos();
	}

	/**
	 * Get proveedores statistics
	 */
	@GetMapping("/estadisticas")
	public String estadisticas(Model model) {
		try {
			long totalProveedores = proveedorService.getTotalProveedores();
			List<Proveedor> topProveedores = proveedorService.getTopProveedores(5);
			List<Proveedor> proveedoresConProductosActivos = proveedorService.findProveedoresWithActiveProductos();

			model.addAttribute("totalProveedores", totalProveedores);
			model.addAttribute("topProveedores", topProveedores);
			model.addAttribute("proveedoresActivos", proveedoresConProductosActivos.size());
			model.addAttribute("titulo", "Estadísticas de Proveedores");

			return "Proveedor/estadisticas";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show proveedor products
	 */
	@GetMapping("/productos/{id}")
	public String verProductosProveedor(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Proveedor> proveedor = proveedorService.findByIdWithProductos(id);

			if (proveedor.isEmpty()) {
				model.addAttribute("error", "Proveedor no encontrado");
				return "error/error";
			}

			model.addAttribute("proveedor", proveedor.get());
			model.addAttribute("productos", proveedor.get().getProductos());
			model.addAttribute("titulo", "Productos del Proveedor: " + proveedor.get().getNombre());

			return "Proveedor/productos";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los productos del proveedor: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Redirect to main proveedor page
	 */
	@GetMapping("")
	public String redirectToList() {
		return "redirect:/proveedores/listar";
	}

	@GetMapping("/")
	public String redirectToListSlash() {
		return "redirect:/proveedores/listar";
	}
}