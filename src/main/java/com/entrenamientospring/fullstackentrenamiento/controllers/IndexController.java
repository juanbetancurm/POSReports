package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ClienteService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.FacturaService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProductoService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.ProveedorService;
import com.entrenamientospring.fullstackentrenamiento.interfaceService.UsuarioService;
import com.entrenamientospring.fullstackentrenamiento.models.Factura;
import com.entrenamientospring.fullstackentrenamiento.models.Producto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class IndexController {

	@Autowired
	private ClienteService clienteService;

	@Autowired
	private ProveedorService proveedorService;

	@Autowired
	private ProductoService productoService;

	@Autowired
	private FacturaService facturaService;

	@Autowired
	private UsuarioService usuarioService;

	/**
	 * Main dashboard
	 */
	@GetMapping("/")
	public String index(Model model) {
		try {
			// Get basic statistics
			long totalClientes = clienteService.getTotalClientes();
			long totalProveedores = proveedorService.getTotalProveedores();
			long totalProductos = productoService.getTotalProductos();
			long productosActivos = productoService.getTotalActiveProductos();
			long totalUsuarios = usuarioService.getTotalUsuarios();

			// Get recent data
			List<Factura> facturasRecientes = facturaService.getRecentFacturas(5);
			List<Producto> productosPocStock = productoService.findProductosWithLowStock(5);

			// Calculate today's sales
			List<Factura> facturasHoy = facturaService.findFacturasFromToday();
			Double ventasHoy = facturasHoy.stream().mapToDouble(Factura::getTotal).sum();

			// Calculate inventory value
			Double valorInventario = productoService.calculateTotalInventoryValue();

			// Add attributes to model
			model.addAttribute("totalClientes", totalClientes);
			model.addAttribute("totalProveedores", totalProveedores);
			model.addAttribute("totalProductos", totalProductos);
			model.addAttribute("productosActivos", productosActivos);
			model.addAttribute("productosInactivos", totalProductos - productosActivos);
			model.addAttribute("totalUsuarios", totalUsuarios);
			model.addAttribute("facturasRecientes", facturasRecientes);
			model.addAttribute("productosPocStock", productosPocStock);
			model.addAttribute("facturasHoy", facturasHoy.size());
			model.addAttribute("ventasHoy", ventasHoy);
			model.addAttribute("valorInventario", valorInventario);
			model.addAttribute("titulo", "Dashboard - Sistema de Inventario");

			return "index";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el dashboard: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Dashboard redirect
	 */
	@GetMapping("/dashboard")
	public String dashboard() {
		return "redirect:/";
	}

	/**
	 * Home redirect
	 */
	@GetMapping("/home")
	public String home() {
		return "redirect:/";
	}

	/**
	 * About page
	 */
	@GetMapping("/about")
	public String about(Model model) {
		model.addAttribute("titulo", "Acerca del Sistema");
		return "about";
	}

	/**
	 * Help page
	 */
	@GetMapping("/help")
	public String help(Model model) {
		model.addAttribute("titulo", "Ayuda del Sistema");
		return "help";
	}

	/**
	 * Profile page (placeholder)
	 */
	@GetMapping("/profile")
	public String profile(Model model) {
		model.addAttribute("titulo", "Perfil de Usuario");
		return "profile";
	}

	/**
	 * Settings page (placeholder)
	 */
	@GetMapping("/settings")
	public String settings(Model model) {
		model.addAttribute("titulo", "Configuración");
		return "settings";
	}

	/**
	 * API endpoint for dashboard data (for AJAX updates)
	 */
	@GetMapping("/api/dashboard-stats")
	@ResponseBody
	public Object getDashboardStats() {
		try {
			return new Object() {
				public long totalClientes = clienteService.getTotalClientes();
				public long totalProveedores = proveedorService.getTotalProveedores();
				public long totalProductos = productoService.getTotalProductos();
				public long productosActivos = productoService.getTotalActiveProductos();
				public long totalUsuarios = usuarioService.getTotalUsuarios();
				public int facturasHoy = facturaService.findFacturasFromToday().size();
				public double ventasHoy = facturaService.findFacturasFromToday()
						.stream().mapToDouble(Factura::getTotal).sum();
				public double valorInventario = productoService.calculateTotalInventoryValue();
				public int alertasPocStock = productoService.findProductosWithLowStock(5).size();
			};
		} catch (Exception e) {
			return new Object() {
				public String error = "Error al cargar estadísticas";
			};
		}
	}

	/**
	 * Create default admin user if none exists
	 */
	@GetMapping("/init")
	public String initializeSystem(Model model) {
		try {
			usuarioService.createDefaultAdminIfNeeded();
			model.addAttribute("mensaje", "Sistema inicializado correctamente");
			model.addAttribute("titulo", "Inicialización del Sistema");
			return "init";
		} catch (Exception e) {
			model.addAttribute("error", "Error al inicializar el sistema: " + e.getMessage());
			return "error/error";
		}
	}
}