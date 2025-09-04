package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProductoService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProveedorService;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import com.entrenamientospring.fullstackentrenamiento.models.Proveedor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/productos")
public class ProductoController {

	@Autowired
	private ProductoService productoService;

	@Autowired
	private ProveedorService proveedorService;

	/**
	 * List all productos
	 */
	@GetMapping("/listar")
	public String listar(Model model) {
		try {
			List<Producto> productos = productoService.listar();
			List<Producto> productosConPocoStock = productoService.findProductosWithLowStock(5);

			model.addAttribute("productos", productos);
			model.addAttribute("productosConPocoStock", productosConPocoStock);
			model.addAttribute("titulo", "Lista de Productos");

			return "producto-listar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar la lista de productos: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show form to create new producto
	 */
	@GetMapping("/insertar")
	public String mostrarFormularioInsertar(Model model) {
		try {
			List<Proveedor> proveedores = proveedorService.listar();

			model.addAttribute("producto", new Producto());
			model.addAttribute("proveedores", proveedores);
			model.addAttribute("titulo", "Crear Nuevo Producto");
			model.addAttribute("accion", "Crear");

			return "producto-insertar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el formulario: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Save new producto
	 */
	@PostMapping("/insertar")
	public String guardarProducto(@Valid @ModelAttribute Producto producto,
								  BindingResult result,
								  Model model,
								  RedirectAttributes redirectAttributes) {

		// Check for validation errors
		if (result.hasErrors()) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("titulo", "Crear Nuevo Producto");
				model.addAttribute("accion", "Crear");
				return "producto-insertar";
			} catch (Exception e) {
				model.addAttribute("error", "Error al cargar el formulario: " + e.getMessage());
				return "error/error";
			}
		}

		try {
			// Set fecha if not provided
			if (producto.getFecha() == null) {
				producto.setFecha(new Date());
			}

			// Set estado if not provided
			if (producto.getEstado() == null || producto.getEstado().trim().isEmpty()) {
				producto.setEstado("Activo");
			}

			productoService.save(producto);
			redirectAttributes.addFlashAttribute("mensaje", "Producto creado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/productos/listar";

		} catch (IllegalArgumentException e) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("error", e.getMessage());
				model.addAttribute("titulo", "Crear Nuevo Producto");
				model.addAttribute("accion", "Crear");
				return "producto-insertar";
			} catch (Exception ex) {
				model.addAttribute("error", "Error al cargar el formulario: " + ex.getMessage());
				return "error/error";
			}
		} catch (Exception e) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("error", "Error al guardar el producto: " + e.getMessage());
				model.addAttribute("titulo", "Crear Nuevo Producto");
				model.addAttribute("accion", "Crear");
				return "producto-insertar";
			} catch (Exception ex) {
				model.addAttribute("error", "Error al cargar el formulario: " + ex.getMessage());
				return "error/error";
			}
		}
	}

	/**
	 * Show form to edit producto
	 */
	@GetMapping("/actualizar/{id}")
	public String mostrarFormularioActualizar(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Producto> producto = productoService.listarId(id);
			List<Proveedor> proveedores = proveedorService.listar();

			if (producto.isEmpty()) {
				model.addAttribute("error", "Producto no encontrado");
				return "error/error";
			}

			model.addAttribute("producto", producto.get());
			model.addAttribute("proveedores", proveedores);
			model.addAttribute("titulo", "Actualizar Producto");
			model.addAttribute("accion", "Actualizar");

			return "producto-actualizar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el producto: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Update producto
	 */
	@PostMapping("/actualizar/{id}")
	public String actualizarProducto(@PathVariable("id") Long id,
									 @Valid @ModelAttribute Producto producto,
									 BindingResult result,
									 Model model,
									 RedirectAttributes redirectAttributes) {

		// Set the ID to ensure we're updating the correct producto
		producto.setId(id);

		// Check for validation errors
		if (result.hasErrors()) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("titulo", "Actualizar Producto");
				model.addAttribute("accion", "Actualizar");
				return "producto-actualizar";
			} catch (Exception e) {
				model.addAttribute("error", "Error al cargar el formulario: " + e.getMessage());
				return "error/error";
			}
		}

		try {
			productoService.save(producto);
			redirectAttributes.addFlashAttribute("mensaje", "Producto actualizado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/productos/listar";

		} catch (IllegalArgumentException e) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("error", e.getMessage());
				model.addAttribute("titulo", "Actualizar Producto");
				model.addAttribute("accion", "Actualizar");
				return "producto-actualizar";
			} catch (Exception ex) {
				model.addAttribute("error", "Error al cargar el formulario: " + ex.getMessage());
				return "error/error";
			}
		} catch (Exception e) {
			try {
				List<Proveedor> proveedores = proveedorService.listar();
				model.addAttribute("proveedores", proveedores);
				model.addAttribute("error", "Error al actualizar el producto: " + e.getMessage());
				model.addAttribute("titulo", "Actualizar Producto");
				model.addAttribute("accion", "Actualizar");
				return "producto-actualizar";
			} catch (Exception ex) {
				model.addAttribute("error", "Error al cargar el formulario: " + ex.getMessage());
				return "error/error";
			}
		}
	}

	/**
	 * Delete/Deactivate producto
	 */
	@GetMapping("/eliminar/{id}")
	public String eliminarProducto(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!productoService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/productos/listar";
			}

			if (!productoService.canDeleteProducto(id)) {
				// If it cannot delete, deactivate instead
				productoService.deactivateProducto(id);
				redirectAttributes.addFlashAttribute("mensaje", "Producto desactivado exitosamente");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/productos/listar";
			}

			productoService.delete(id);
			redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el producto: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/productos/listar";
	}

	/**
	 * Activate producto
	 */
	@GetMapping("/activar/{id}")
	public String activarProducto(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!productoService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Producto no encontrado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/productos/listar";
			}

			productoService.activateProducto(id);
			redirectAttributes.addFlashAttribute("mensaje", "Producto activado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al activar el producto: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/productos/listar";
	}

	/**
	 * View producto details
	 */
	@GetMapping("/ver/{id}")
	public String verProducto(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Producto> producto = productoService.listarId(id);

			if (producto.isEmpty()) {
				model.addAttribute("error", "Producto no encontrado");
				return "error/error";
			}

			Double stockValue = productoService.calculateProductStockValue(id);
			boolean needsRestocking = productoService.needsRestocking(id);

			model.addAttribute("producto", producto.get());
			model.addAttribute("stockValue", stockValue);
			model.addAttribute("needsRestocking", needsRestocking);
			model.addAttribute("titulo", "Detalles del Producto");

			return "Producto/ver";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los detalles del producto: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Search productos
	 */
	@GetMapping("/buscar")
	public String buscarProductos(@RequestParam(value = "nombre", required = false) String nombre,
								  @RequestParam(value = "estado", required = false) String estado,
								  @RequestParam(value = "proveedorId", required = false) Long proveedorId,
								  @RequestParam(value = "minPrice", required = false) Double minPrice,
								  @RequestParam(value = "maxPrice", required = false) Double maxPrice,
								  Model model) {
		try {
			List<Producto> productos;
			List<Proveedor> proveedores = proveedorService.listar();

			// If no search parameters, show all
			if ((nombre == null || nombre.trim().isEmpty()) &&
					(estado == null || estado.trim().isEmpty()) &&
					proveedorId == null && minPrice == null && maxPrice == null) {
				productos = productoService.listar();
			} else {
				productos = productoService.findByMultipleCriteria(nombre, estado, proveedorId, minPrice, maxPrice);
			}

			model.addAttribute("productos", productos);
			model.addAttribute("proveedores", proveedores);
			model.addAttribute("titulo", "Resultados de Búsqueda - Productos");
			model.addAttribute("nombre", nombre);
			model.addAttribute("estado", estado);
			model.addAttribute("proveedorId", proveedorId);
			model.addAttribute("minPrice", minPrice);
			model.addAttribute("maxPrice", maxPrice);

			return "producto-listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error en la búsqueda: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show productos with low stock
	 */
	@GetMapping("/poco-stock")
	public String productosPocStock(Model model) {
		try {
			List<Producto> productos = productoService.getLowStockProductos();

			model.addAttribute("productos", productos);
			model.addAttribute("titulo", "Productos con Poco Stock");
			model.addAttribute("alerta", true);

			return "producto-listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar productos con poco stock: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * API endpoint to get producto by id (for AJAX calls)
	 */
	@GetMapping("/api/{id}")
	@ResponseBody
	public Producto getProductoById(@PathVariable("id") Long id) {
		Optional<Producto> producto = productoService.listarId(id);
		return producto.orElse(null);
	}

	/**
	 * API endpoint to get active productos (for dropdowns)
	 */
	@GetMapping("/api/activos")
	@ResponseBody
	public List<Producto> getActiveProductos() {
		return productoService.findActiveProductos();
	}

	/**
	 * API endpoint to check stock availability
	 */
	@GetMapping("/api/{id}/stock/{cantidad}")
	@ResponseBody
	public boolean checkStock(@PathVariable("id") Long id, @PathVariable("cantidad") Integer cantidad) {
		return productoService.hasStock(id, cantidad);
	}

	/**
	 * API endpoint to get producto stock info
	 */
	@GetMapping("/api/{id}/stock-info")
	@ResponseBody
	public Object getStockInfo(@PathVariable("id") Long id) {
		Optional<Producto> producto = productoService.listarId(id);
		if (producto.isEmpty()) {
			return null;
		}

		Producto p = producto.get();
		return new Object() {
			public Long id = p.getId();
			public String nombre = p.getNombre();
			public Integer stock = p.getCantidad();
			public Double precio = p.getValor();
			public String estado = p.getEstado();
			public boolean hasStock = p.hasStock();
			public boolean needsRestocking = productoService.needsRestocking(id);
		};
	}

	/**
	 * Update stock form
	 */
	@GetMapping("/actualizar-stock/{id}")
	public String mostrarFormularioActualizarStock(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Producto> producto = productoService.listarId(id);

			if (producto.isEmpty()) {
				model.addAttribute("error", "Producto no encontrado");
				return "error/error";
			}

			model.addAttribute("producto", producto.get());
			model.addAttribute("titulo", "Actualizar Stock - " + producto.get().getNombre());

			return "Producto/actualizar-stock";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el producto: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Update stock
	 */
	@PostMapping("/actualizar-stock/{id}")
	public String actualizarStock(@PathVariable("id") Long id,
								  @RequestParam("nuevoStock") Integer nuevoStock,
								  RedirectAttributes redirectAttributes) {
		try {
			if (nuevoStock < 0) {
				redirectAttributes.addFlashAttribute("mensaje", "El stock no puede ser negativo");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/productos/actualizar-stock/" + id;
			}

			productoService.updateStock(id, nuevoStock);
			redirectAttributes.addFlashAttribute("mensaje", "Stock actualizado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/productos/listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar el stock: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/productos/actualizar-stock/" + id;
		}
	}

	/**
	 * Get productos statistics
	 */
	@GetMapping("/estadisticas")
	public String estadisticas(Model model) {
		try {
			long totalProductos = productoService.getTotalProductos();
			long productosActivos = productoService.getTotalActiveProductos();
			Double valorInventario = productoService.calculateTotalInventoryValue();
			List<Producto> topProductos = productoService.getTopProductos(5);
			List<Producto> productosPocStock = productoService.getLowStockProductos();

			model.addAttribute("totalProductos", totalProductos);
			model.addAttribute("productosActivos", productosActivos);
			model.addAttribute("productosInactivos", totalProductos - productosActivos);
			model.addAttribute("valorInventario", valorInventario);
			model.addAttribute("topProductos", topProductos);
			model.addAttribute("productosPocStock", productosPocStock);
			model.addAttribute("titulo", "Estadísticas de Productos");

			return "Producto/estadisticas";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Redirect to main producto page
	 */
	@GetMapping("")
	public String redirectToList() {
		return "redirect:/productos/listar";
	}

	@GetMapping("/")
	public String redirectToListSlash() {
		return "redirect:/productos/listar";
	}
}