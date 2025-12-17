package com.backend_Tienda_de_licor.Service;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.backend_Tienda_de_licor.Entity.Producto;
import com.backend_Tienda_de_licor.Repository.ProductoRepository;

@Service
public class ProductoServices {
    @Autowired private ProductoRepository productoRepository;
    public List<Producto> mostrar(){ return productoRepository.findAll(); }
    public Producto guardar(Producto producto) { return productoRepository.save(producto); }
    public Producto actualizar(Producto producto) { return productoRepository.save(producto); }
    public Optional<Producto> buscarPorId(Long id) { return productoRepository.findById(id); }
    public void eliminar(Long id) { productoRepository.deleteById(id); }
}