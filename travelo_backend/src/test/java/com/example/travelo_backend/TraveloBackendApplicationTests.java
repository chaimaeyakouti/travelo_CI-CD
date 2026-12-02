package com.example.travelo_backend;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Desactive pour les tests unitaires CI sans base MySQL")
class TraveloBackendApplicationTests {

    @Test
    void contextLoads() {
    }
}