package com.eventospro.proveedores.repository;

import com.eventospro.proveedores.domain.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, String> {

}
