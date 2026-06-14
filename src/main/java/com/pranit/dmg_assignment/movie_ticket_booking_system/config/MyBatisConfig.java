package com.pranit.dmg_assignment.movie_ticket_booking_system.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.pranit.dmg_assignment.movie_ticket_booking_system.mapper")
public class MyBatisConfig {
}
