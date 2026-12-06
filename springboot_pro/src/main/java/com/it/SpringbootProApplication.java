package com.it;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.it.mapper")
@EnableScheduling // 阅读量刷库任务（ArticlePvTask）需要它才会被调度
public class SpringbootProApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringbootProApplication.class, args);
	}

}
