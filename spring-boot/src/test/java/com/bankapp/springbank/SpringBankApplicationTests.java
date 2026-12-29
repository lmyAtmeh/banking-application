package com.bankapp.springbank;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SpringBankApplicationTests {

    // TODO: why is this test important,fix it
    // TODO: Add Ja-coco plugin
    // make the mvn clean install work
    // what phase of maven life cycle triggers the jacoco
    //
    @Test
    void contextLoads() {
    }

}
