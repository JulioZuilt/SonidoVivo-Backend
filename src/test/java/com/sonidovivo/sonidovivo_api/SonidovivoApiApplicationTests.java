package com.sonidovivo.sonidovivo_api;

import com.sonidovivo.sonidovivo_api.model.Producto;
import com.sonidovivo.sonidovivo_api.repository.ProductoRepository;
import com.sonidovivo.sonidovivo_api.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SonidovivoApiApplicationTests {

	@Autowired
	private ProductoRepository productoRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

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
