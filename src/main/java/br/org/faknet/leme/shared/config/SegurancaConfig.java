package br.org.faknet.leme.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Negar por padrão (docs/SECURITY.md). Login próprio e perfis chegam na Fase 1. */
@Configuration
class SegurancaConfig {

	@Bean
	SecurityFilterChain filtros(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(a -> a
						.requestMatchers("/css/**", "/js/**", "/webjars/**", "/actuator/health", "/error", "/favicon.ico").permitAll()
						.anyRequest().authenticated())
				.formLogin(Customizer.withDefaults())
				// shortcut: a tela de login padrão usa <style> inline; tirar 'unsafe-inline' com o login próprio (Fase 1)
				.headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives(
						"default-src 'self'; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'")))
				.build();
	}

}
