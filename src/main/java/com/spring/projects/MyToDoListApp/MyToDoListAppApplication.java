package com.spring.projects.MyToDoListApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MyToDoListAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyToDoListAppApplication.class, args);
	}

}
