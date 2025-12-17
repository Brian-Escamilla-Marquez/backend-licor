package com.backend_Tienda_de_licor.Controller;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.backend_Tienda_de_licor.Entity.Producto;
import com.backend_Tienda_de_licor.Service.ProductoServices;

@RestController
@RequestMapping("api/Producto")
public class ProductoController {

    @Autowired private ProductoServices productoServices;

    @GetMapping("/mostrar") public List<Producto> mostrar() { return productoServices.mostrar(); }
    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Optional<Producto> producto = productoServices.buscarPorId(id);
        if (producto.isPresent()) { return ResponseEntity.ok(producto.get()); }
        else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Producto no encontrado")); }
    }
    @GetMapping("/buscar") 
    public ResponseEntity<?> buscarPorNombre(@RequestParam String nombre) { 
        try {
            List<Producto> productos = productoServices.mostrar();
            List<Producto> productosFiltrados = productos.stream()
                .filter(p -> p.getNombreproducto().toLowerCase().contains(nombre.toLowerCase()))
                .toList();
            return ResponseEntity.ok(productosFiltrados);
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error en la búsqueda: " + e.getMessage())); }
    }

    @PostMapping("/guardar-con-imagen")
    public ResponseEntity<?> guardarConImagen(
            @RequestParam("nombreproducto") String nombreproducto,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "tipoLicor", required = false) String tipoLicor,
            @RequestParam(value = "presentacion", required = false) String presentacion,
            @RequestParam("preciounitario") BigDecimal preciounitario,
            @RequestParam("stock") int stock,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen) {
        
        try {
            Producto producto = new Producto();
            producto.setNombreproducto(nombreproducto);
            producto.setDescripcion(descripcion);
            producto.setTipoLicor(tipoLicor);
            producto.setPresentacion(presentacion);
            producto.setPreciounitario(preciounitario);
            producto.setStock(stock);
            
            if (imagen != null && !imagen.isEmpty()) {
                byte[] imageBytes = imagen.getBytes();
                producto.setImagen(imageBytes);
                producto.setImagenTipo(imagen.getContentType());
            }
            Producto productoGuardado = productoServices.guardar(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(productoGuardado);
        } catch (IOException e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al procesar imagen: " + e.getMessage())); } 
          catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al guardar producto: " + e.getMessage())); }
    }
    
    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Producto producto) {
        try {
            Producto productoGuardado = productoServices.guardar(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(productoGuardado);
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al guardar producto: " + e.getMessage())); }
    }
    
    @PutMapping("/actualizar-con-imagen/{id}")
    public ResponseEntity<?> actualizarConImagen(
            @PathVariable Long id,
            @RequestParam(value = "nombreproducto", required = false) String nombreproducto,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "tipoLicor", required = false) String tipoLicor,
            @RequestParam(value = "presentacion", required = false) String presentacion,
            @RequestParam(value = "preciounitario", required = false) BigDecimal preciounitario,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen) {
        
        try {
            Optional<Producto> productoExistente = productoServices.buscarPorId(id);
            if (!productoExistente.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Producto no encontrado"));
            }
            
            Producto productoActual = productoExistente.get();
            
            if (nombreproducto != null) productoActual.setNombreproducto(nombreproducto);
            if (descripcion != null) productoActual.setDescripcion(descripcion);
            if (tipoLicor != null) productoActual.setTipoLicor(tipoLicor);
            if (presentacion != null) productoActual.setPresentacion(presentacion);
            if (preciounitario != null) productoActual.setPreciounitario(preciounitario);
            if (stock != null) productoActual.setStock(stock);
            
            if (imagen != null && !imagen.isEmpty()) {
                productoActual.setImagen(imagen.getBytes());
                productoActual.setImagenTipo(imagen.getContentType());
                productoActual.setImagenBase64(null); // Limpiar caché de base64
            }
            
            Producto actualizado = productoServices.actualizar(productoActual);
            return ResponseEntity.ok(actualizado);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al procesar la imagen"));
        }
    }
    
    @PutMapping("/actualizar/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Producto producto) {
        try {
            Optional<Producto> productoExistente = productoServices.buscarPorId(id);
            if (!productoExistente.isPresent()) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Producto no encontrado")); }
            
            Producto productoActual = productoExistente.get();
            
            if (producto.getNombreproducto() != null) { productoActual.setNombreproducto(producto.getNombreproducto()); }
            if (producto.getDescripcion() != null) { productoActual.setDescripcion(producto.getDescripcion()); }
            if (producto.getTipoLicor() != null) { productoActual.setTipoLicor(producto.getTipoLicor()); }
            if (producto.getPresentacion() != null) { productoActual.setPresentacion(producto.getPresentacion()); }
            if (producto.getPreciounitario() != null) { productoActual.setPreciounitario(producto.getPreciounitario()); }
            if (producto.getStock() >= 0) { productoActual.setStock(producto.getStock()); }
            
            Producto productoActualizado = productoServices.actualizar(productoActual);
            return ResponseEntity.ok(productoActualizado);
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al actualizar producto: " + e.getMessage())); }
    }
    
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
             Optional<Producto> productoExistente = productoServices.buscarPorId(id);
             if (productoExistente.isPresent()) {
                 productoServices.eliminar(id);
                 return ResponseEntity.ok(Map.of("mensaje", "Producto eliminado correctamente"));
             } else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Producto no encontrado")); }
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al eliminar producto: " + e.getMessage())); }
    }
    
    @GetMapping("/imagen/{id}")
    public ResponseEntity<?> obtenerImagen(@PathVariable Long id) {
        try {
            Optional<Producto> producto = productoServices.buscarPorId(id);
            if (producto.isPresent() && producto.get().getImagen() != null) {
                Producto p = producto.get();
                Map<String, Object> response = new HashMap<>();
                response.put("base64", Base64.getEncoder().encodeToString(p.getImagen()));
                response.put("urlBase64", p.getImagenBase64());
                return ResponseEntity.ok(response);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Imagen no encontrada para el producto"));
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al obtener imagen: " + e.getMessage())); }
    }
}