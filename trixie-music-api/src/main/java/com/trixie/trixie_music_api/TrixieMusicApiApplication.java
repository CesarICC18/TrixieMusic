package com.trixie.trixie_music_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TrixieMusicApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrixieMusicApiApplication.class, args);
	}
}
