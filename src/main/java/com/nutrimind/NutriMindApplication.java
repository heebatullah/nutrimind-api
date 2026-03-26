package com.nutrimind;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ╔══════════════════════════════════════════════════════════╗
 *  NutriMind API - Entry Point
 *  AI-Powered Nutrition Intelligence REST API
 *  Built with Spring Boot + Google Gemini AI
 * ╚══════════════════════════════════════════════════════════╝
 *
 * @SpringBootApplication does 3 things in one annotation:
 *   1. @Configuration   - marks this as a config class
 *   2. @EnableAutoConfiguration - auto-configures Spring based on dependencies
 *   3. @ComponentScan   - scans for Spring components in this package
 */
@SpringBootApplication
public class NutriMindApplication {

    public static void main(String[] args) {
        SpringApplication.run(NutriMindApplication.class, args);
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║        🥗 NutriMind API is Running!              ║");
        System.out.println("║   Visit: http://localhost:8080/foods             ║");
        System.out.println("║   AI Analyze: POST /foods/analyze                ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println();
    }
}
