package com.tcc2.ellemVeigaOficial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EllemVeigaOficialApplication {
	public static void main(String[] args) {
		SpringApplication.run(EllemVeigaOficialApplication.class, args);
		System.err.println("Acesse em http://localhost:8080/login");
	
	}
} 
