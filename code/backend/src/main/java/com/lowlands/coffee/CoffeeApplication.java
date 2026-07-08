package com.lowlands.coffee;

import com.lowlands.coffee.config.DatabaseEnvironment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CoffeeApplication {

	public static void main(String[] args) {
		DatabaseEnvironment.applyDatasourceSystemProperties(System.getenv(), System.getProperties());
		SpringApplication.run(CoffeeApplication.class, args);
	}

}
