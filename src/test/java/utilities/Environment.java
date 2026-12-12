package utilities;

/** Immutable view of one profile in {@code src/test/resources/environments.yaml}. */
public record Environment(String name, String url, String username, String password) { }
