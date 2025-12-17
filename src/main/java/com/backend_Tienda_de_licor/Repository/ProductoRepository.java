package com.backend_Tienda_de_licor.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.backend_Tienda_de_licor.Entity.Producto;
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {}