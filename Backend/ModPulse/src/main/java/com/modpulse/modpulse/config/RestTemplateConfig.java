package com.modpulse.modpulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.time.Duration;

@Configuration
public class RestTemplateConfig {
    /**
     * This creates the rest object to be injected anwehere it is needed so only one instance is used
     * instead of multiple throughout the program
     * @return rest template to use
     */
    @Bean
    public RestTemplate restTemplate(){
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        RestTemplate template = new RestTemplate(factory);
        template.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().set("User-Agent", "RyanHoefer/ModPulse/0.0.1 (https://github.com/RyanHoefer/ModPulse)");
            return execution.execute(request, body);
        });
        return template;
    }
}
