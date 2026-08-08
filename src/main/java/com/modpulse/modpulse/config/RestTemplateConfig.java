package com.modpulse.modpulse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    /**
     * This creates the rest object to be injected anwehere it is needed so only one instance is used
     * instead of multiple throughout the program
     * @return rest template to use
     */
    @Bean
    public RestTemplate restTemplate(){
        return new RestTemplate();
    }
}
