package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ClienteService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.FacturaService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProductoService;
import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import com.entrenamientospring.fullstackentrenamiento.models.FacturaHasProducto;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

	@Autowired
	private FacturaService facturaService;

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private ProductoService productoService;

	/**
	 * List all facturas
	 */
	@GetMapping("/listar")
	public String listar(Model model) {
		try {
			List<Factura> facturas = facturaService.listar();
			List<Factura> facturasRecientes = facturaService.getRecentFacturas(10);

			model.addAttribute("facturas", facturas);
			model.addAttribute("facturasRecientes", facturasRecientes);
			model.addAttribute("titulo", "Lista de Facturas");

			return "factura-listar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar la lista de facturas: " + e.getMessage());
			model.addAttribute("facturas", List.of()); // Empty list to prevent template errors
			model.addAttribute("titulo", "Error - Lista de Facturas");
			return "factura-listar";
		}
	}

	/**
	 * Show form to create new factura
	 */
	@GetMapping("/insertar")
	public String mostrarFormularioInsertar(Model model, RedirectAttributes redirectAttributes) {
		try {
			List<Cliente> clientes = clienteService.listar();
			List<Producto> productos = productoService.findActiveProductos();

			model.addAttribute("factura", new Factura());
			model.addAttribute("clientes", clientes);
			model.addAttribute("productos", productos);
			model.addAttribute("titulo", "Crear Nueva Factura");
			model.addAttribute("accion", "Crear");

			return "factura-insertar";
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar el formulario: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Create new factura (Step 1: Select cliente)
	 */
	@PostMapping("/crear")
	public String crearFactura(@RequestParam("clienteId") Long clienteId,
							   RedirectAttributes redirectAttributes) {
		try {
			if (clienteId == null) {
				redirectAttributes.addFlashAttribute("mensaje", "Debe seleccionar un cliente");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/insertar";
			}

			Factura factura = facturaService.createFactura(clienteId);
			redirectAttributes.addFlashAttribute("mensaje", "Factura creada. Ahora agregue productos.");
			redirectAttributes.addFlashAttribute("tipoMensaje", "info");

			return "redirect:/facturas/agregar-productos/" + factura.getId();

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al crear la factura: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/insertar";
		}
	}

	/**
	 * Show form to add products to factura
	 */
	@GetMapping("/agregar-productos/{id}")
	public String mostrarFormularioAgregarProductos(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			if (id == null || id <= 0) {
				redirectAttributes.addFlashAttribute("mensaje", "ID de factura inválido");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			Optional<Factura> factura = facturaService.findByIdWithDetails(id);
			if (factura.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "Factura #" + id + " no encontrada");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			List<Producto> productos = productoService.findActiveProductos();
			List<FacturaHasProducto> productosEnFactura = facturaService.getFacturaProducts(id);

			model.addAttribute("factura", factura.get());
			model.addAttribute("productos", productos);
			model.addAttribute("productosEnFactura", productosEnFactura);
			model.addAttribute("titulo", "Agregar Productos a Factura #" + id);

			return "agregar-productos";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar la factura: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Add product to factura
	 */
	@PostMapping("/agregar-producto")
	public String agregarProducto(@RequestParam("facturaId") Long facturaId,
								  @RequestParam("productoId") Long productoId,
								  @RequestParam("cantidad") Integer cantidad,
								  RedirectAttributes redirectAttributes) {
		try {
			if (cantidad == null || cantidad <= 0) {
				redirectAttributes.addFlashAttribute("mensaje", "La cantidad debe ser mayor a cero");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/agregar-productos/" + facturaId;
			}

			// Validate stock before adding
			if (!facturaService.validateStock(productoId, cantidad)) {
				Optional<Producto> producto = productoService.listarId(productoId);
				String nombreProducto = producto.isPresent() ? producto.get().getNombre() : "Producto";
				int stockDisponible = producto.isPresent() ? producto.get().getCantidad() : 0;

				redirectAttributes.addFlashAttribute("mensaje",
						String.format("Stock insuficiente para %s. Stock disponible: %d", nombreProducto, stockDisponible));
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/facturas/agregar-productos/" + facturaId;
			}

			boolean agregado = facturaService.addProductToFactura(facturaId, productoId, cantidad);

			if (agregado) {
				redirectAttributes.addFlashAttribute("mensaje", "Producto agregado exitosamente");
				redirectAttributes.addFlashAttribute("tipoMensaje", "success");
			} else {
				redirectAttributes.addFlashAttribute("mensaje", "Error al agregar el producto");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			}

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al agregar el producto: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/facturas/agregar-productos/" + facturaId;
	}

	/**
	 * Remove product from factura
	 */
	@PostMapping("/remover-producto")
	public String removerProducto(@RequestParam("facturaId") Long facturaId,
								  @RequestParam("productoId") Long productoId,
								  RedirectAttributes redirectAttributes) {
		try {
			boolean removido = facturaService.removeProductFromFactura(facturaId, productoId);

			if (removido) {
				redirectAttributes.addFlashAttribute("mensaje", "Producto removido exitosamente");
				redirectAttributes.addFlashAttribute("tipoMensaje", "success");
			} else {
				redirectAttributes.addFlashAttribute("mensaje", "Error al remover el producto");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			}

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al remover el producto: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/facturas/agregar-productos/" + facturaId;
	}

	/**
	 * Update product quantity in factura
	 */
	@PostMapping("/actualizar-cantidad")
	public String actualizarCantidad(@RequestParam("facturaId") Long facturaId,
									 @RequestParam("productoId") Long productoId,
									 @RequestParam("nuevaCantidad") Integer nuevaCantidad,
									 RedirectAttributes redirectAttributes) {
		try {
			if (nuevaCantidad != null && nuevaCantidad < 0) {
				redirectAttributes.addFlashAttribute("mensaje", "La cantidad no puede ser negativa");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/agregar-productos/" + facturaId;
			}

			boolean actualizado = facturaService.updateProductQuantityInFactura(facturaId, productoId, nuevaCantidad);

			if (actualizado) {
				if (nuevaCantidad == null || nuevaCantidad == 0) {
					redirectAttributes.addFlashAttribute("mensaje", "Producto removido exitosamente");
				} else {
					redirectAttributes.addFlashAttribute("mensaje", "Cantidad actualizada exitosamente");
				}
				redirectAttributes.addFlashAttribute("tipoMensaje", "success");
			} else {
				redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar la cantidad");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			}

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al actualizar la cantidad: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/facturas/agregar-productos/" + facturaId;
	}

	/**
	 * Finalize factura
	 */
	@PostMapping("/finalizar/{id}")
	public String finalizarFactura(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			Optional<Factura> factura = facturaService.findByIdWithDetails(id);
			if (factura.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "Factura no encontrada");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			List<FacturaHasProducto> productos = facturaService.getFacturaProducts(id);
			if (productos.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede finalizar una factura sin productos");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/agregar-productos/" + id;
			}

			facturaService.finalizeFactura(id);
			redirectAttributes.addFlashAttribute("mensaje", "Factura finalizada exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/facturas/listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al finalizar la factura: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/agregar-productos/" + id;
		}
	}

	/**
	 * View factura details
	 */
	@GetMapping("/ver/{id}")
	public String verFactura(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			if (id == null || id <= 0) {
				redirectAttributes.addFlashAttribute("mensaje", "ID de factura inválido");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			Optional<Factura> factura = facturaService.findByIdWithDetails(id);

			if (factura.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "Factura #" + id + " no encontrada");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			List<FacturaHasProducto> productos = facturaService.getFacturaProducts(id);

			model.addAttribute("factura", factura.get());
			model.addAttribute("productos", productos);
			model.addAttribute("titulo", "Detalles de Factura #" + id);

			return "Factura/ver";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar los detalles de la factura: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Print factura (PDF view) - FIXED VERSION WITH PROPER ERROR HANDLING
	 */
	@GetMapping("/imprimir/{id}")
	public String imprimirFactura(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			// Validate ID parameter
			if (id == null || id <= 0) {
				redirectAttributes.addFlashAttribute("mensaje", "ID de factura inválido");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			// Check if factura exists
			Optional<Factura> factura = facturaService.findByIdWithDetails(id);
			if (factura.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "Factura #" + id + " no encontrada");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			// Check if factura has products
			List<FacturaHasProducto> productos = facturaService.getFacturaProducts(id);
			if (productos == null || productos.isEmpty()) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede imprimir la factura #" + id + " porque no tiene productos");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/facturas/listar";
			}

			Factura facturaEntity = factura.get();

			// Validate cliente exists
			if (facturaEntity.getCliente() == null) {
				redirectAttributes.addFlashAttribute("mensaje", "La factura #" + id + " no tiene cliente asociado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			// Check if factura has valid total
			if (facturaEntity.getTotal() == null || facturaEntity.getTotal() <= 0) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede imprimir la factura #" + id + " porque no tiene un total válido");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/facturas/listar";
			}

			// Company information (you can make this configurable)
			Map<String, String> empresaInfo = new HashMap<>();
			empresaInfo.put("nombre", "Rock & Burger S.A.S");
			empresaInfo.put("nit", "900.123.456-7");
			empresaInfo.put("direccion", "Calle 123 #45-67, Medellín, Colombia");
			empresaInfo.put("telefono", "+57 (4) 123-4567");
			empresaInfo.put("email", "info@rockburger.com");
			empresaInfo.put("website", "www.rockburger.com");

			// Invoice summary calculations
			int totalItems = productos.stream()
					.filter(p -> p.getCantidad() != null)
					.mapToInt(FacturaHasProducto::getCantidad)
					.sum();

			double subtotal = facturaEntity.getTotal();
			double impuestos = subtotal * 0.19; // 19% IVA (adjust as needed)
			double totalConImpuestos = subtotal + impuestos;

			// Print date and time
			String fechaImpresion = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

			// Consecutive number formatting
			String numeroFactura = String.format("FAC-%06d", facturaEntity.getId());

			// Add all data to model
			model.addAttribute("factura", facturaEntity);
			model.addAttribute("productos", productos);
			model.addAttribute("empresaInfo", empresaInfo);
			model.addAttribute("totalItems", totalItems);
			model.addAttribute("subtotal", subtotal);
			model.addAttribute("impuestos", impuestos);
			model.addAttribute("totalConImpuestos", totalConImpuestos);
			model.addAttribute("fechaImpresion", fechaImpresion);
			model.addAttribute("numeroFactura", numeroFactura);
			model.addAttribute("titulo", "Factura de Venta #" + numeroFactura);

			return "Factura/imprimir";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar la factura para imprimir: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Delete/Cancel factura
	 */
	@GetMapping("/eliminar/{id}")
	public String eliminarFactura(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!facturaService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Factura no encontrada");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/facturas/listar";
			}

			facturaService.cancelFactura(id);
			redirectAttributes.addFlashAttribute("mensaje", "Factura cancelada y stock restaurado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar la factura: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/facturas/listar";
	}

	/**
	 * Search facturas
	 */
	@GetMapping("/buscar")
	public String buscarFacturas(@RequestParam(value = "clienteId", required = false) Long clienteId,
								 @RequestParam(value = "fechaInicio", required = false)
								 @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
								 @RequestParam(value = "fechaFin", required = false)
								 @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
								 @RequestParam(value = "montoMin", required = false) Double montoMin,
								 @RequestParam(value = "montoMax", required = false) Double montoMax,
								 Model model, RedirectAttributes redirectAttributes) {
		try {
			List<Factura> facturas;
			List<Cliente> clientes = clienteService.listar();

			// If no search parameters, show all
			if (clienteId == null && fechaInicio == null && fechaFin == null &&
					montoMin == null && montoMax == null) {
				facturas = facturaService.listar();
			} else {
				facturas = facturaService.findByMultipleCriteria(clienteId, fechaInicio, fechaFin, montoMin, montoMax);
			}

			model.addAttribute("facturas", facturas);
			model.addAttribute("clientes", clientes);
			model.addAttribute("titulo", "Resultados de Búsqueda - Facturas");
			model.addAttribute("clienteId", clienteId);
			model.addAttribute("fechaInicio", fechaInicio);
			model.addAttribute("fechaFin", fechaFin);
			model.addAttribute("montoMin", montoMin);
			model.addAttribute("montoMax", montoMax);

			return "factura-listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error en la búsqueda: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * API endpoint to get stock info for producto (for AJAX calls)
	 */
	@GetMapping("/api/stock/{productoId}")
	@ResponseBody
	public Object getStockInfo(@PathVariable("productoId") Long productoId) {
		try {
			Optional<Producto> producto = productoService.listarId(productoId);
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
				public String mensaje = "Stock del Producto: " + p.getCantidad();
			};

		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * API endpoint to validate stock
	 */
	@GetMapping("/api/validar-stock/{productoId}/{cantidad}")
	@ResponseBody
	public Object validateStock(@PathVariable("productoId") Long productoId,
								@PathVariable("cantidad") Integer cantidad) {
		try {
			boolean hasStock = facturaService.validateStock(productoId, cantidad);
			Optional<Producto> producto = productoService.listarId(productoId);

			if (producto.isEmpty()) {
				return new Object() {
					public boolean valid = false;
					public String mensaje = "Producto no encontrado";
				};
			}

			Producto p = producto.get();
			return new Object() {
				public boolean valid = hasStock;
				public Integer stockDisponible = p.getCantidad();
				public String mensaje = hasStock ?
						"Stock disponible" :
						"Stock insuficiente. Disponible: " + p.getCantidad();
			};

		} catch (Exception e) {
			return new Object() {
				public boolean valid = false;
				public String mensaje = "Error al validar stock";
			};
		}
	}

	/**
	 * Show facturas from today
	 */
	@GetMapping("/hoy")
	public String facturasHoy(Model model, RedirectAttributes redirectAttributes) {
		try {
			List<Factura> facturas = facturaService.findFacturasFromToday();

			model.addAttribute("facturas", facturas);
			model.addAttribute("titulo", "Facturas de Hoy");
			model.addAttribute("filtroActivo", "Hoy");

			return "factura-listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar las facturas de hoy: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Show facturas from current month
	 */
	@GetMapping("/mes-actual")
	public String facturasMesActual(Model model, RedirectAttributes redirectAttributes) {
		try {
			List<Factura> facturas = facturaService.findFacturasFromCurrentMonth();

			model.addAttribute("facturas", facturas);
			model.addAttribute("titulo", "Facturas del Mes Actual");
			model.addAttribute("filtroActivo", "Mes Actual");

			return "factura-listar";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar las facturas del mes: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Get facturas statistics
	 */
	@GetMapping("/estadisticas")
	public String estadisticas(Model model, RedirectAttributes redirectAttributes) {
		try {
			long totalFacturas = facturaService.listar().size();
			List<Factura> facturasHoy = facturaService.findFacturasFromToday();
			List<Factura> facturasMes = facturaService.findFacturasFromCurrentMonth();
			List<Object[]> topClientes = facturaService.getTopClientesBySales();
			List<Object[]> productosVendidos = facturaService.getMostSoldProductos();

			// Calculate totals
			Double ventasHoy = facturasHoy.stream().mapToDouble(Factura::getTotal).sum();
			Double ventasMes = facturasMes.stream().mapToDouble(Factura::getTotal).sum();

			model.addAttribute("totalFacturas", totalFacturas);
			model.addAttribute("facturasHoy", facturasHoy.size());
			model.addAttribute("facturasMes", facturasMes.size());
			model.addAttribute("ventasHoy", ventasHoy);
			model.addAttribute("ventasMes", ventasMes);
			model.addAttribute("topClientes", topClientes);
			model.addAttribute("productosVendidos", productosVendidos);
			model.addAttribute("titulo", "Estadísticas de Facturas");

			return "Factura/estadisticas";

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al cargar las estadísticas: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
			return "redirect:/facturas/listar";
		}
	}

	/**
	 * Redirect to main factura page
	 */
	@GetMapping("")
	public String redirectToList() {
		return "redirect:/facturas/listar";
	}

	@GetMapping("/")
	public String redirectToListSlash() {
		return "redirect:/facturas/listar";
	}
}