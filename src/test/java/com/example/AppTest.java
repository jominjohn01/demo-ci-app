package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    void greetingContainsName() {
        assertEquals("Hello Jenkins from the CI/CD pipeline\n", App.greeting("Jenkins"));
    }
}
