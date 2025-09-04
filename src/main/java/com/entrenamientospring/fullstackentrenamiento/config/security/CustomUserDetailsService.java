package com.entrenamientospring.fullstackentrenamiento.config.security;

import com.entrenamientospring.fullstackentrenamiento.interfaceService.UsuarioService;
import com.entrenamientospring.fullstackentrenamiento.models.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private UsuarioService usuarioService;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		// Find user by email (email is used as username)
		Optional<Usuario> optionalUsuario = usuarioService.findByEmail(email);

		if (optionalUsuario.isEmpty()) {
			throw new UsernameNotFoundException("Usuario no encontrado con email: " + email);
		}

		Usuario usuario = optionalUsuario.get();

		// Convert roles to Spring Security authorities
		List<GrantedAuthority> authorities = new ArrayList<>();
		authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().toUpperCase()));

		// Return Spring Security UserDetails
		return User.builder()
				.username(usuario.getEmail())
				.password(usuario.getPassword()) // Password is already encrypted
				.authorities(authorities)
				.accountExpired(false)
				.accountLocked(false)
				.credentialsExpired(false)
				.disabled(false)
				.build();
	}
}