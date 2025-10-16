package com.del.app;

import com.del.app.utils.CommonUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;


/**
 * The program implements an application that simply works as web based service for front end
 * @version 1.0
 * @since   2023-02-17
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class DelCapitalApplication {

	public static void main(String[] args){
		SpringApplication.run(DelCapitalApplication.class, args);

		CommonUtils.init();
	}
}
