package com.example.Service_reg;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.TimeZone;

@SpringBootTest
class ServiceRegApplicationTests {
    @BeforeAll
    static void setup() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC")); // ← add this
    }
	@Test
	void contextLoads() {
	}

}
