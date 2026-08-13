package ai.dashaun.sashizu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.config.server.environment.EnvironmentController;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.cloud.bus.enabled=false",
        "spring.cloud.config.server.git.clone-on-start=false",
        "spring.docker.compose.enabled=false",
        "management.otlp.metrics.export.enabled=false",
        "management.opentelemetry.logging.export.otlp.enabled=false",
        "management.opentelemetry.tracing.export.otlp.enabled=false"
})
class SashizuApplicationContextTest {

    @Autowired
    private EnvironmentController environmentController;

    @Test
    void configServerEndpointIsAvailable() {
        assertThat(environmentController).isNotNull();
    }
}
