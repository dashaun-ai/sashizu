package ai.dashaun.sashizu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.FileSystemResource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * /monitor and /actuator/busrefresh are unauthenticated, so Sashizu must only be routable inside the platform.
 */
class CloudFoundryManifestTest {

    @Test
    void onlyTheInternalRouteIsMapped() throws Exception {
        var manifest = new YamlPropertySourceLoader()
                .load("manifest", new FileSystemResource("manifest.yml")).getFirst();

        assertThat(manifest.getProperty("applications[0].routes[0].route")).isEqualTo("sashizu.apps.internal");
        assertThat(manifest.getProperty("applications[0].routes[1].route")).isNull();
    }
}
