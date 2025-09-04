package com.entrenamientospring.fullstackentrenamiento.controllers;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.ClienteService;
import com.entrenamientospring.fullstackentrenamiento.models.Cliente;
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
@RequestMapping("/clientes")
public class ClienteController {

	@Autowired
	private ClienteService clienteService;

	/**
	 * List all clientes
	 */
	@GetMapping("/listar")
	public String listar(Model model) {
		try {
			List<Cliente> clientes = clienteService.listar();
			model.addAttribute("clientes", clientes);
			model.addAttribute("titulo", "Lista de Clientes");

			return "cliente-listar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar la lista de clientes: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Show form to create new cliente
	 */
	@GetMapping("/insertar")
	public String mostrarFormularioInsertar(Model model) {
		model.addAttribute("cliente", new Cliente());
		model.addAttribute("titulo", "Crear Nuevo Cliente");
		model.addAttribute("accion", "Crear");

		return "cliente-insertar";
	}

	/**
	 * Save new cliente
	 */
	@PostMapping("/insertar")
	public String guardarCliente(@Valid @ModelAttribute Cliente cliente,
								 BindingResult result,
								 Model model,
								 RedirectAttributes redirectAttributes) {

		// Check for validation errors
		if (result.hasErrors()) {
			model.addAttribute("titulo", "Crear Nuevo Cliente");
			model.addAttribute("accion", "Crear");
			return "cliente-insertar";
		}

		try {
			// Additional business validation
			if (clienteService.existsByCedula(cliente.getCedula())) {
				result.rejectValue("cedula", "error.cliente", "Ya existe un cliente con esta cédula");
				model.addAttribute("titulo", "Crear Nuevo Cliente");
				model.addAttribute("accion", "Crear");
				return "cliente-insertar";
			}

			clienteService.save(cliente);
			redirectAttributes.addFlashAttribute("mensaje", "Cliente creado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/clientes/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Cliente");
			model.addAttribute("accion", "Crear");
			return "cliente-insertar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al guardar el cliente: " + e.getMessage());
			model.addAttribute("titulo", "Crear Nuevo Cliente");
			model.addAttribute("accion", "Crear");
			return "cliente-insertar";
		}
	}

	/**
	 * Show form to edit cliente
	 */
	@GetMapping("/actualizar/{id}")
	public String mostrarFormularioActualizar(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Cliente> cliente = clienteService.listarId(id);

			if (cliente.isEmpty()) {
				model.addAttribute("error", "Cliente no encontrado");
				return "error/error";
			}

			model.addAttribute("cliente", cliente.get());
			model.addAttribute("titulo", "Actualizar Cliente");
			model.addAttribute("accion", "Actualizar");

			return "cliente-actualizar";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar el cliente: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Update cliente
	 */
	@PostMapping("/actualizar/{id}")
	public String actualizarCliente(@PathVariable("id") Long id,
									@Valid @ModelAttribute Cliente cliente,
									BindingResult result,
									Model model,
									RedirectAttributes redirectAttributes) {

		// Set the ID to ensure we're updating the correct cliente
		cliente.setId(id);

		// Check for validation errors
		if (result.hasErrors()) {
			model.addAttribute("titulo", "Actualizar Cliente");
			model.addAttribute("accion", "Actualizar");
			return "cliente-actualizar";
		}

		try {
			// Check if cedula belongs to another cliente
			Optional<Cliente> existingCliente = clienteService.findByCedula(cliente.getCedula());
			if (existingCliente.isPresent() && !existingCliente.get().getId().equals(id)) {
				result.rejectValue("cedula", "error.cliente", "Ya existe otro cliente con esta cédula");
				model.addAttribute("titulo", "Actualizar Cliente");
				model.addAttribute("accion", "Actualizar");
				return "cliente-actualizar";
			}

			clienteService.save(cliente);
			redirectAttributes.addFlashAttribute("mensaje", "Cliente actualizado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

			return "redirect:/clientes/listar";

		} catch (IllegalArgumentException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("titulo", "Actualizar Cliente");
			model.addAttribute("accion", "Actualizar");
			return "cliente-actualizar";
		} catch (Exception e) {
			model.addAttribute("error", "Error al actualizar el cliente: " + e.getMessage());
			model.addAttribute("titulo", "Actualizar Cliente");
			model.addAttribute("accion", "Actualizar");
			return "cliente-actualizar";
		}
	}

	/**
	 * Delete cliente
	 */
	@GetMapping("/eliminar/{id}")
	public String eliminarCliente(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			if (!clienteService.existsById(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "Cliente no encontrado");
				redirectAttributes.addFlashAttribute("tipoMensaje", "error");
				return "redirect:/clientes/listar";
			}

			if (!clienteService.canDeleteCliente(id)) {
				redirectAttributes.addFlashAttribute("mensaje", "No se puede eliminar el cliente porque tiene facturas asociadas");
				redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
				return "redirect:/clientes/listar";
			}

			clienteService.delete(id);
			redirectAttributes.addFlashAttribute("mensaje", "Cliente eliminado exitosamente");
			redirectAttributes.addFlashAttribute("tipoMensaje", "success");

		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("mensaje", "Error al eliminar el cliente: " + e.getMessage());
			redirectAttributes.addFlashAttribute("tipoMensaje", "error");
		}

		return "redirect:/clientes/listar";
	}

	/**
	 * View cliente details
	 */
	@GetMapping("/ver/{id}")
	public String verCliente(@PathVariable("id") Long id, Model model) {
		try {
			Optional<Cliente> cliente = clienteService.findByIdWithFacturas(id);

			if (cliente.isEmpty()) {
				model.addAttribute("error", "Cliente no encontrado");
				return "error/error";
			}

			model.addAttribute("cliente", cliente.get());
			model.addAttribute("titulo", "Detalles del Cliente");

			return "Cliente/ver";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar los detalles del cliente: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * Search clientes
	 */
	@GetMapping("/buscar")
	public String buscarClientes(@RequestParam(value = "nombre", required = false) String nombre,
								 @RequestParam(value = "cedula", required = false) String cedula,
								 @RequestParam(value = "telefono", required = false) String telefono,
								 Model model) {
		try {
			List<Cliente> clientes;

			// If no search parameters, show all
			if ((nombre == null || nombre.trim().isEmpty()) &&
					(cedula == null || cedula.trim().isEmpty()) &&
					(telefono == null || telefono.trim().isEmpty())) {
				clientes = clienteService.listar();
			} else {
				clientes = clienteService.findByMultipleCriteria(nombre, cedula, telefono);
			}

			model.addAttribute("clientes", clientes);
			model.addAttribute("titulo", "Resultados de Búsqueda - Clientes");
			model.addAttribute("nombre", nombre);
			model.addAttribute("cedula", cedula);
			model.addAttribute("telefono", telefono);

			return "cliente-listar";

		} catch (Exception e) {
			model.addAttribute("error", "Error en la búsqueda: " + e.getMessage());
			return "error/error";
		}
	}

	/**
	 * API endpoint to get cliente by cedula (for AJAX calls)
	 */
	@GetMapping("/api/por-cedula/{cedula}")
	@ResponseBody
	public Cliente getClienteByCedula(@PathVariable("cedula") String cedula) {
		Optional<Cliente> cliente = clienteService.findByCedula(cedula);
		return cliente.orElse(null);
	}

	/**
	 * API endpoint to check if cedula exists (for AJAX validation)
	 */
	@GetMapping("/api/existe-cedula/{cedula}")
	@ResponseBody
	public boolean existsByCedula(@PathVariable("cedula") String cedula) {
		return clienteService.existsByCedula(cedula);
	}

	/**
	 * Get clientes statistics
	 */
	@GetMapping("/estadisticas")
	public String estadisticas(Model model) {
		try {
			long totalClientes = clienteService.getTotalClientes();
			List<Cliente> topClientes = clienteService.getTopClientes(5);

			model.addAttribute("totalClientes", totalClientes);
			model.addAttribute("topClientes", topClientes);
			model.addAttribute("titulo", "Estadísticas de Clientes");

			return "Cliente/estadisticas";

		} catch (Exception e) {
			model.addAttribute("error", "Error al cargar las estadísticas: " + e.getMessage());
			return "error/error";
		}
	}
}