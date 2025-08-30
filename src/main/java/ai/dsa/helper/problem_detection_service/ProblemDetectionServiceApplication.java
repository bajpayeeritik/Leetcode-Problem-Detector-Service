// src/main/java/ai/dsa/helper/problem_detection_service/ProblemDetectionServiceApplication.java
package ai.dsa.helper.problem_detection_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class ProblemDetectionServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(ProblemDetectionServiceApplication.class, args);
	}
}
