package com.kjm.authgate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;


@SpringBootApplication
//@MapperScan(basePackages = {
//		"com.kjm.authgate.frm.mapper"
//})
@ConfigurationPropertiesScan //JwtProperties.java와 관련있음
//@Import(config.com.kjm.authgate.WebConfig.class)
public class WebApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebApplication.class, args);
	}

}
