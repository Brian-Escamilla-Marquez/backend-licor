package com.backend_Tienda_de_licor.Controller;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.backend_Tienda_de_licor.Entity.Ticket;
import com.backend_Tienda_de_licor.Service.TicketService;

@RestController
@RequestMapping("api/Ticket")
public class TicketController {
    @Autowired private TicketService ticketService;
    @GetMapping("/mostrar") public List<Ticket> mostrar(){ return ticketService.mostrar(); }
    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Optional<Ticket> ticket = ticketService.buscarPorId(id);
        if (ticket.isPresent()) { return ResponseEntity.ok(ticket.get()); }
        else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Ticket no encontrado")); }
    }
    
    
 // ✅ AGREGAR ESTE MÉTODO AL TicketController
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<?> buscarPorUsuario(@PathVariable Long idUsuario) {
        try {
            // Obtenemos todos y filtramos por ID de usuario
            List<Ticket> tickets = ticketService.mostrar();
            List<Ticket> ticketsFiltrados = tickets.stream()
                .filter(t -> t.getUsuario() != null && t.getUsuario().getIdUsuario().equals(idUsuario))
                .toList();
            
            return ResponseEntity.ok(ticketsFiltrados);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error al buscar tickets: " + e.getMessage()));
        }
    }
    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Ticket ticket) {
        try {
            ticket.setIdTicket(null);
            if (ticket.getUsuario() == null || ticket.getUsuario().getIdUsuario() == null || ticket.getUsuario().getIdUsuario() == 0L) { return ResponseEntity.badRequest().body(Map.of("error", "El usuario es requerido")); }
            if (ticket.getProducto() == null || ticket.getProducto().getIdproducto() == null || ticket.getProducto().getIdproducto() == 0L) { return ResponseEntity.badRequest().body(Map.of("error", "El producto es requerido")); }
            if (ticket.getCantidad() <= 0) { return ResponseEntity.badRequest().body(Map.of("error", "La cantidad debe ser mayor a 0")); }
            if (ticket.getTotal() == null || ticket.getTotal().doubleValue() <= 0) { return ResponseEntity.badRequest().body(Map.of("error", "El total debe ser mayor a 0")); }
            if (ticket.getMetodoPago() == null || ticket.getMetodoPago().getIdMetodoPago() == null || ticket.getMetodoPago().getIdMetodoPago() == 0L) { return ResponseEntity.badRequest().body(Map.of("error", "El método de pago es requerido")); }
            if (ticket.getFechaCompra() == null) { ticket.setFechaCompra(LocalDateTime.now()); }
            Ticket ticketGuardado = ticketService.guardar(ticket);
            return ResponseEntity.status(HttpStatus.CREATED).body(ticketGuardado);
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al guardar ticket: " + e.getMessage())); }
    }
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
             Optional<Ticket> ticketExistente = ticketService.buscarPorId(id);
             if (ticketExistente.isPresent()) {
                 ticketService.eliminar(id);
                 return ResponseEntity.ok(Map.of("mensaje", "Ticket eliminado correctamente"));
             } else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Ticket no encontrado")); }
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al eliminar ticket: " + e.getMessage())); }
    }
}