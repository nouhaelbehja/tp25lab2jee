package com.example.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

@SpringBootTest(properties = "spring.cloud.consul.enabled=false")
class GatewayRoutesTest {

    @Autowired
    private RouteLocator routes;

    @Test
    void lesRoutesPassentParLesNomsLogiques() {
        assertThat(routes.getRoutes().map(Route::getUri).map(Object::toString).collectList().block())
                .contains("lb://service-client", "lb://service-voiture");
    }
}
