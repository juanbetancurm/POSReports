package com.entrenamientospring.fullstackentrenamiento.config;

import com.entrenamientospring.fullstackentrenamiento.config.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(authz -> authz
						// Public resources
						.requestMatchers("/css/**", "/js/**", "/img/**", "/favicon.ico").permitAll()
						.requestMatchers("/init", "/api/dashboard-stats").permitAll()
						// All other requests require authentication
						.anyRequest().authenticated()
				)
				.formLogin(form -> form
						.loginPage("/login")
						.loginProcessingUrl("/login")
						.defaultSuccessUrl("/", true)
						.failureUrl("/login?error=true")
						.usernameParameter("username")
						.passwordParameter("password")
						.permitAll()
				)
				.logout(logout -> logout
						.logoutUrl("/logout")
						.logoutSuccessUrl("/login?logout=true")
						.invalidateHttpSession(true)
						.deleteCookies("JSESSIONID")
						.permitAll()
				)
				.sessionManagement(session -> session
						.maximumSessions(1)
						.maxSessionsPreventsLogin(false)
						.sessionRegistry(sessionRegistry())
				)
				.headers(headers -> headers
						.frameOptions(frameOpts -> frameOpts.sameOrigin())
						.contentTypeOptions(withDefaults()) // adjust as needed
						.httpStrictTransportSecurity(hsts -> hsts
								.maxAgeInSeconds(31_536_000)
								.includeSubDomains(true)
								.preload(true) // optional
						)
				)
				.csrf(csrf -> csrf
						.ignoringRequestMatchers("/api/**")
				);

		return http.build();
	}

	/*
	@Bean
	public UserDetailsService userDetailsService() {
		// Create default admin user from application.properties values
		UserDetails admin = User.builder()
				.username("admin")
				.password(passwordEncoder().encode("12345"))
				.roles("ADMIN", "USER")
				.build();

		return new InMemoryUserDetailsManager(admin);
	}
	*/
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SessionRegistry sessionRegistry() {
		return new SessionRegistryImpl();
	}
}