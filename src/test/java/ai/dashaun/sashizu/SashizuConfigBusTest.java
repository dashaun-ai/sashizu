package ai.dashaun.sashizu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.bus.BusBridge;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Starts the application with Config Bus, as production does. Incompatible Spring Cloud versions stop it here.
 * RabbitMQ is not needed: the listener keeps retrying in the background.
 */
@SpringBootTest(properties = {
        "spring.rabbitmq.port=1",
        "spring.cloud.config.server.git.clone-on-start=false",
        "spring.docker.compose.enabled=false",
        "management.otlp.metrics.export.enabled=false",
        "management.opentelemetry.logging.export.otlp.enabled=false",
        "management.opentelemetry.tracing.export.otlp.enabled=false"
})
class SashizuConfigBusTest {

    @Autowired
    private BusBridge busBridge;

    @Test
    void startsWithConfigBus() {
        assertThat(busBridge).isNotNull();
    }
}
