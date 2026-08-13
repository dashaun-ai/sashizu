package ai.dashaun.sashizu;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class TelemetryLogBridge implements ApplicationRunner {

    private final OpenTelemetry openTelemetry;

    TelemetryLogBridge(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    public void run(ApplicationArguments args) {
        OpenTelemetryAppender.install(openTelemetry);
        LoggerFactory.getLogger(TelemetryLogBridge.class).info("otel_log_bridge_ready service_name=sashizu");
    }
}
