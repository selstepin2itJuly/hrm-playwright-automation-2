package utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Loads the active environment profile (dev/qa/sit) from environments.yaml. */
public final class EnvironmentLoader {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentLoader.class);
    private static final Path CONFIG_PATH = Path.of("src", "test", "resources", "environments.yaml");

    private EnvironmentLoader() { }

    /** Profile comes from the {@code -Denv=qa} system property; defaults to dev. */
    public static Environment load() {
        String profile = System.getProperty("env", "dev");
        log.info("Loading environment profile: {}", profile);
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            @SuppressWarnings("unchecked")
            Map<String, Map<String, String>> profiles = new Yaml().load(in);
            Map<String, String> values = profiles.get(profile);
            if (values == null) {
                throw new IllegalArgumentException("Unknown environment profile: " + profile);
            }
            return new Environment(profile, values.get("url"),
                    values.get("username"), values.get("password"));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load " + CONFIG_PATH, e);
        }
    }
}
