package com.backend_Tienda_de_licor.Controller;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.backend_Tienda_de_licor.Entity.MetodoPago;
import com.backend_Tienda_de_licor.Service.MetodoPagoService;

@RestController
@RequestMapping("api/MetodoPago")
public class MetodoPagoController {
    @Autowired private MetodoPagoService metodoPagoService;
    @GetMapping("/mostrar")
    public List<MetodoPago> mostrar(){ return metodoPagoService.mostrar(); }
    @PostMapping("/guardar")
    public MetodoPago guardar(@RequestBody MetodoPago metodoPago) { return metodoPagoService.guardar(metodoPago); }
    @PutMapping("/actualizar")
    public ResponseEntity<?> actualizar(@RequestBody MetodoPago metodoPago) {
        try {
            Optional<MetodoPago> metodoPagoExistente = metodoPagoService.buscarPorId(metodoPago.getIdMetodoPago());
            if (metodoPagoExistente.isPresent()) {
                MetodoPago metodoPagoActualizado = metodoPagoService.actualizar(metodoPago);
                return ResponseEntity.ok(metodoPagoActualizado);
            } else { return ResponseEntity.notFound().build(); }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar el método de pago: " + e.getMessage());
        }
    }
}