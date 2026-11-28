package com.eventospro.eventos.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

	private final SeedData seedData;

	public DataSeeder(SeedData seedData) {
		this.seedData = seedData;
	}

	@Override
	public void run(String... args) {
		seedData.seedSalones();
		seedData.seedServicios();
		seedData.seedEventos();
	}

}
