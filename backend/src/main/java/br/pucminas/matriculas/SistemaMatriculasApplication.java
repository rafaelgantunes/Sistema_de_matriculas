package br.pucminas.matriculas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SistemaMatriculasApplication {

	public static void main(String[] args) {
		SpringApplication.run(SistemaMatriculasApplication.class, args);
	}

}
