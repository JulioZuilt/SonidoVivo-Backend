package com.sonidovivo.sonidovivo_api;

import com.sonidovivo.sonidovivo_api.model.Producto;
import com.sonidovivo.sonidovivo_api.repository.ProductoRepository;
import com.sonidovivo.sonidovivo_api.repository.UsuarioRepository;
import com.sonidovivo.sonidovivo_api.security.JwtService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SonidovivoApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductoRepository productoRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	void contextLoads() {
	}

	@Test
	void creaAdministradorPredeterminadoAlIniciar() {
		var admin = usuarioRepository.findByCorreoIgnoreCase("admin@sonidovivo.cl").orElseThrow();

		assertThat(admin.getRol()).isEqualTo("ADMIN");
		assertThat(admin.getActivo()).isTrue();
		assertThat(passwordEncoder.matches("admin@123", admin.getPasswordHash())).isTrue();
	}

	@Test
	@Transactional
	void administradorPuedeRegistrarUsuarioDesdeLaRutaBase() throws Exception {
		String token = jwtService.generarToken("admin@sonidovivo.cl", "ADMIN");
		String password = "clave-segura";

		mockMvc.perform(post("/api/v1/usuarios")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nombre": "Usuario",
								  "apellido": "De Prueba",
								  "correo": "usuario-prueba@sonidovivo.cl",
								  "fechaNacimiento": "1998-04-10",
								  "passwordHash": "%s"
								}
								""".formatted(password)))
				.andExpect(status().isCreated());

		var usuario = usuarioRepository.findByCorreoIgnoreCase("usuario-prueba@sonidovivo.cl").orElseThrow();
		assertThat(usuario.getPasswordHash()).isNotEqualTo(password);
		assertThat(passwordEncoder.matches(password, usuario.getPasswordHash())).isTrue();
	}

	@Test
	@Transactional
	void administradorActualizaLaContrasenaCodificada() throws Exception {
		var admin = usuarioRepository.findByCorreoIgnoreCase("admin@sonidovivo.cl").orElseThrow();
		String token = jwtService.generarToken("admin@sonidovivo.cl", "ADMIN");
		String password = "nueva-clave-segura";

		mockMvc.perform(put("/api/v1/usuarios/{id}", admin.getId())
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "nombre": "Administrador",
								  "apellido": "Sonido Vivo",
								  "correo": "admin@sonidovivo.cl",
								  "fechaNacimiento": "1990-01-01",
								  "passwordHash": "%s"
								}
								""".formatted(password)))
				.andExpect(status().isOk());

		var actualizado = usuarioRepository.findById(admin.getId()).orElseThrow();
		assertThat(actualizado.getPasswordHash()).isNotEqualTo(password);
		assertThat(passwordEncoder.matches(password, actualizado.getPasswordHash())).isTrue();
	}

	@Test
	@Transactional
	void descuentaStockSoloCuandoHayCantidadDisponible() {
		Producto producto = new Producto();
		producto.setNombre("Producto para prueba de stock");
		producto.setPrecio(100.0);
		producto.setStock(3);
		producto = productoRepository.saveAndFlush(producto);

		assertThat(productoRepository.descontarStockSiDisponible(producto.getId(), 2)).isEqualTo(1);
		assertThat(productoRepository.descontarStockSiDisponible(producto.getId(), 2)).isZero();
		entityManager.clear();
		assertThat(productoRepository.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(1);
	}

}
