package br.org.faknet.leme.shared.web;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Página de referência dos componentes, só no desenvolvimento. */
@Controller
@Profile("dev")
class GuiaController {

	@GetMapping({ "/", "/guia" })
	String guia() {
		return "guia";
	}

}
