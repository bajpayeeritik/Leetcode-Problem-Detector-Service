// src/main/java/ai/dsa/helper/problem_detection_service/config/TimeConfigProperties.java
package ai.dsa.helper.problem_detection_service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app.time-config")
public class TimeConfigProperties {
    private Map<String, Integer> leetcode;
    private Map<String, Integer> geeksforgeeks;
    private Map<String, Integer> codeforces;
    private Map<String, Integer> spoj;
}
