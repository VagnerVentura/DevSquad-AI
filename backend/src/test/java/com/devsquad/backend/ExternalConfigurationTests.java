package com.devsquad.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {"SERVER_ADDRESS=127.0.0.2", "SERVER_PORT=18080"}
)
class ExternalConfigurationTests {

    @Autowired
    private Environment environment;

    @Test
    void serverConfigurationCanBeOverridden() {
        assertThat(environment.getProperty("server.address")).isEqualTo("127.0.0.2");
        assertThat(Binder.get(environment).bind("server.port", Integer.class).orElse(-1))
                .isEqualTo(18080);
    }
}
