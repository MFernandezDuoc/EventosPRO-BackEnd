package com.eventospro.cupones.repository;

import com.eventospro.cupones.domain.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuponRepository extends JpaRepository<Cupon, String> {

}