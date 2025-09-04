package com.entrenamientospring.fullstackentrenamiento.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

	@GetMapping("/login")
	public String login(@RequestParam(value = "error", required = false) String error,
						@RequestParam(value = "logout", required = false) String logout,
						Model model) {

		if (error != null) {
			model.addAttribute("error", "Credenciales inválidas. Por favor, intente nuevamente.");
		}

		if (logout != null) {
			model.addAttribute("mensaje", "Ha cerrado sesión correctamente.");
		}

		model.addAttribute("titulo", "Iniciar Sesión - Sistema de Inventario");
		return "login";
	}

	@GetMapping("/access-denied")
	public String accessDenied(Model model) {
		model.addAttribute("titulo", "Acceso Denegado");
		model.addAttribute("error", "No tiene permisos para acceder a esta página.");
		return "error/access-denied";
	}
}