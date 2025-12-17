package com.backend_Tienda_de_licor.Controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.backend_Tienda_de_licor.Entity.Usuario;
import com.backend_Tienda_de_licor.Service.UsuarioService;

@RestController
@RequestMapping("api/Usuario")
public class UsuarioController {
    @Autowired private UsuarioService usuarioService;
    @GetMapping("/mostrar") public List<Usuario> mostrar(){ return usuarioService.mostrar(); }
    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Optional<Usuario> usuario = usuarioService.buscarPorId(id);
        if (usuario.isPresent()) { return ResponseEntity.ok(usuario.get()); }
        else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no encontrado")); }
    }
    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Usuario usuario) {
        try {
            if (usuario.getCorreoUsuario() == null || usuario.getCorreoUsuario().isEmpty()) { return ResponseEntity.badRequest().body(Map.of("error", "El correo es requerido")); }
            if (usuario.getContrasena() == null || usuario.getContrasena().isEmpty()) { return ResponseEntity.badRequest().body(Map.of("error", "La contraseña es requerida")); }
            if (usuario.getRol() == null || usuario.getRol().getId_rol() == 0) {
                com.backend_Tienda_de_licor.Entity.Rol rolCliente = new com.backend_Tienda_de_licor.Entity.Rol();
                rolCliente.setId_rol(2);
                usuario.setRol(rolCliente);
            }
            Usuario usuarioGuardado = usuarioService.guardar(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(usuarioGuardado);
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al guardar usuario: " + e.getMessage())); }
    }
    @PutMapping("/actualizar/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        try {
            Optional<Usuario> usuarioExistente = usuarioService.buscarPorId(id);
            if (usuarioExistente.isPresent()) {
                Usuario usuarioActual = usuarioExistente.get();
                if (usuario.getNombreUsuario() != null) { usuarioActual.setNombreUsuario(usuario.getNombreUsuario()); }
                if (usuario.getApellidoUsuario() != null) { usuarioActual.setApellidoUsuario(usuario.getApellidoUsuario()); }
                if (usuario.getCorreoUsuario() != null) { usuarioActual.setCorreoUsuario(usuario.getCorreoUsuario()); }
                if (usuario.getContrasena() != null) { usuarioActual.setContrasena(usuario.getContrasena()); }
                if (usuario.getTelefono() != null) { usuarioActual.setTelefono(usuario.getTelefono()); }
                if (usuario.getDireccion() != null) { usuarioActual.setDireccion(usuario.getDireccion()); }
                if (usuario.getRol() != null) { usuarioActual.setRol(usuario.getRol()); }
                Usuario usuarioActualizado = usuarioService.actualizar(usuarioActual);
                return ResponseEntity.ok(usuarioActualizado);
            } else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no encontrado")); }
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al actualizar usuario: " + e.getMessage())); }
    }
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
             Optional<Usuario> usuarioExistente = usuarioService.buscarPorId(id);
             if (usuarioExistente.isPresent()) {
                 usuarioService.eliminar(id);
                 return ResponseEntity.ok(Map.of("mensaje", "Usuario eliminado correctamente"));
             } else { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Usuario no encontrado")); }
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Error al eliminar usuario: " + e.getMessage())); }
    }
    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam String correo, @RequestParam String contrasena) {
        try {
            List<Usuario> usuarios = usuarioService.mostrar();
            for (Usuario usuario : usuarios) {
                if (usuario.getCorreoUsuario().equals(correo) && usuario.getContrasena().equals(contrasena)) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("usuario", usuario);
                    response.put("rol", usuario.getRol());
                    return ResponseEntity.ok(response);
                }
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "error", "Credenciales incorrectas"));
        } catch (Exception e) { return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "error", "Error en el servidor: " + e.getMessage())); }
    }
}