package ai.dashaun.sashizu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;
import static org.assertj.core.api.Assertions.assertThat;

class SashizuApplicationContractTest {

    @Test
    void applicationIsAConfigServer() throws Exception {
        Class<?> application = Class.forName("ai.dashaun.sashizu.SashizuApplication");

        assertThat(application.getAnnotations())
                .extracting(annotation -> annotation.annotationType().getName())
                .contains("org.springframework.cloud.config.server.EnableConfigServer");
    }

    @Test
    void shippedConfigurationPointsAtOkiteAndTheSharedPlatformServices() throws Exception {
        var properties = new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yml")).getFirst();

        assertThat(properties.getProperty("spring.cloud.config.server.git.uri"))
                .isEqualTo("${SASHIZU_GIT_URI:https://github.com/dashaun-ai/okite.git}");
        assertThat(properties.getProperty("spring.rabbitmq.host"))
                .isEqualTo("${SASHIZU_RABBITMQ_HOST:localhost}");
        assertThat(properties.getProperty("management.opentelemetry.resource-attributes.service.name"))
                .isEqualTo("sashizu");
        assertThat(properties.getProperty("management.otlp.metrics.export.url"))
                .isEqualTo("${OTEL_EXPORTER_OTLP_METRICS_ENDPOINT:http://localhost:4318/v1/metrics}");
    }
}
