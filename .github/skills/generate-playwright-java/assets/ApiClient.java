// ApiClient.java -> src/test/java/utilities/ApiClient.java
// Logging API wrapper: every call is logged via SLF4J and attached to Allure.

package utilities;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Wraps a Playwright {@code APIRequestContext} so every exchange is
 * logged with SLF4J and attached to the Allure report.
 */
public class ApiClient {

    private final Logger log = LoggerFactory.getLogger(getClass());
    private final APIRequestContext request;

    public ApiClient(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse get(String endpoint) {
        return logAndAttach("GET", endpoint, request.get(endpoint));
    }

    public APIResponse post(String endpoint, String jsonBody) {
        return logAndAttach("POST", endpoint, request.post(endpoint,
                new com.microsoft.playwright.options.RequestOptions().setData(jsonBody)));
    }

    public APIResponse put(String endpoint, String jsonBody) {
        return logAndAttach("PUT", endpoint, request.put(endpoint,
                new com.microsoft.playwright.options.RequestOptions().setData(jsonBody)));
    }

    public APIResponse delete(String endpoint) {
        return logAndAttach("DELETE", endpoint, request.delete(endpoint));
    }

    private APIResponse logAndAttach(String method, String endpoint, APIResponse response) {
        log.info("{} {} -> {} ({})", method, endpoint, response.status(),
                response.statusText());
        log.debug("Response body: {}", response.text());

        // Allure: attach request/response summary as text attachment
        String summary = method + " " + endpoint + "\n"
                + "Status: " + response.status() + " " + response.statusText() + "\n"
                + "Headers:\n" + response.headers() + "\n"
                + "Body:\n" + response.text();
        Allure.addAttachment(method + " " + endpoint, "text/plain", summary);

        return response;
    }

    /** Sets basic auth header on the wrapped context for API-only scenarios. */
    public static String basicAuthHeader(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
