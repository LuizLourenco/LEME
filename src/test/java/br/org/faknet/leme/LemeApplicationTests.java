package br.org.faknet.leme;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Import(TestcontainersConfig.class)
class LemeApplicationTests {

	@Autowired
	MockMvc mvc;

	@Test
	void modulosRespeitamAsFronteiras() {
		ApplicationModules.of(LemeApplication.class).verify();
	}

	@Test
	void semLoginSoSaudeEArquivosEstaticos() throws Exception {
		mvc.perform(get("/guia")).andExpect(status().is3xxRedirection());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
		// sem isto o favicon vira a "página salva" e o login termina num erro 500
		mvc.perform(get("/favicon.ico")).andExpect(status().isNotFound());
		mvc.perform(get("/css/app.css")).andExpect(status().isOk()).andExpect(content().string(containsString("#1e3a5f")));
		mvc.perform(get("/webjars/htmx.org/dist/htmx.min.js")).andExpect(status().isOk());
		mvc.perform(get("/webjars/alpinejs__csp/dist/cdn.min.js")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser
	void guiaDeComponentesComCsp() throws Exception {
		mvc.perform(get("/guia"))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
				.andExpect(content().string(containsString("Finalizar venda")))
				.andExpect(content().string(containsString("Exemplo de livro")));
	}

}
