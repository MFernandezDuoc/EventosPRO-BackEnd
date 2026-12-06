package com.eventospro.inventario.repository;

import com.eventospro.inventario.domain.InventarioItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventarioItemRepository extends JpaRepository<InventarioItem, String> {

}