package com.modpulse.modpulse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"MONGODB_URI=mongodb://127.0.0.1:27017/modpulse_context_test", "spring.data.mongodb.auto-index-creation=false"})
class ModPulseApplicationTests {

    @Test
    void contextLoads() {
    }

}
