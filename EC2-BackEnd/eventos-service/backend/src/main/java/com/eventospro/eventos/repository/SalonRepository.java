package com.eventospro.eventos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventospro.eventos.model.Salon;

public interface SalonRepository extends JpaRepository<Salon, String> {

}
