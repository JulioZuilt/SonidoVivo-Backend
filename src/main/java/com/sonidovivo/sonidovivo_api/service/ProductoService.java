package com.sonidovivo.sonidovivo_api.service;

import com.sonidovivo.sonidovivo_api.model.Producto;
import com.sonidovivo.sonidovivo_api.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository repository;

    public List<Producto> getProductos(){
        return repository.findAll();
    }

    public Optional<Producto> getProducto(Long id){
        return repository.findById(id);
    }

    public Producto saveProducto(Producto producto){
        return repository.save(producto);
    }

    @Transactional
    public void descontarStock(Map<Long, Long> itemsCompra) {
        Map<Long, Long> cantidades = new TreeMap<>();
        cantidades.putAll(itemsCompra);

        for (Map.Entry<Long, Long> item : cantidades.entrySet()) {
            if (item.getValue() > Integer.MAX_VALUE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad solicitada es demasiado grande");
            }

            int cantidad = item.getValue().intValue();
            if (repository.descontarStockSiDisponible(item.getKey(), cantidad) == 0) {
                if (repository.findById(item.getKey()).isEmpty()) {
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontró el producto con ID " + item.getKey()
                    );
                }
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para el producto con ID " + item.getKey()
                );
            }
        }
    }

    public Producto updateProducto(Long id, Producto producto){
        Optional<Producto> existe = getProducto(id);

        if(existe.isEmpty()) {
            throw new RuntimeException("No encontrado");
        } else {
            return repository.save(producto);
        }
    }

    public void deleteProducto(Long id){
        if(repository.existsById(id))
            repository.deleteById(id);
        else
            throw new RuntimeException("No encontrado");
    }
}