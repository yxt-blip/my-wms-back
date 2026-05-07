package com.itluna.tile.mywmsback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.itluna.tile.mywmsback.wms.repo")
@SpringBootApplication
public class MyWmsBackApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyWmsBackApplication.class, args);
	}

}
