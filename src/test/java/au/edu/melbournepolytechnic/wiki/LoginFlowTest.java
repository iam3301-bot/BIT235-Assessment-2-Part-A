// Donghan Shi | Student ID: S1580675
// Keep the test below the application's root package so Spring can discover its configuration.
package au.edu.melbournepolytechnic.wiki;

// Import JUnit's single-case and table-driven tests, plus Spring's MVC testing support.
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

// Import request builders, response checks and string matchers for the rendered HTML.
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// Start the application context and test the real controller, service, repository and templates together.
@SpringBootTest
@AutoConfigureMockMvc
class LoginFlowTest {

    // Inject the MVC client that dispatches requests through Spring without opening a network port.
    @Autowired
    private MockMvc mvc;

    // Run the same form checks for both supported entry addresses.
    @ParameterizedTest
    @ValueSource(strings = {"/", "/login"})
    void opensTheLoginForm(String address) throws Exception {
        // Perform a GET, then check the HTTP status, selected view and controls rendered for the browser.
        mvc.perform(get(address))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(containsString("method=\"post\"")))
                .andExpect(content().string(containsString("action=\"/login\"")))
                .andExpect(content().string(containsString("name=\"username\"")))
                .andExpect(content().string(containsString("type=\"password\"")));
    }

    // Submit the single accepted pair and verify both the model and the visible greeting.
    @Test
    void acceptsTheAdministrator() throws Exception {
        mvc.perform(post("/login").param("username", "donghan").param("password", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("welcome"))
                .andExpect(model().attribute("username", "donghan"))
                .andExpect(model().attributeDoesNotExist("password"))
                .andExpect(content().string(containsString("Welcome, donghan!")));
    }

    // Each CSV row represents one invalid submission. Quoted values preserve spaces and empty fields.
    @ParameterizedTest
    @CsvSource({"donghan,wrong", "other,123", "other,wrong", "Donghan,123", "' donghan',123",
            "donghan,'123 '", "'',123", "donghan,''", "'',''"})
    void rejectsInvalidCredentials(String username, String password) throws Exception {
        // A failed check must use the error view and offer a path to a fresh form.
        mvc.perform(post("/login").param("username", username).param("password", password))
                .andExpect(status().isOk())
                .andExpect(view().name("error-login"))
                .andExpect(model().attribute("errorMessage", "The username or password is incorrect."))
                .andExpect(model().attributeDoesNotExist("password"))
                .andExpect(content().string(containsString("The username or password is incorrect.")))
                .andExpect(content().string(containsString("href=\"/login\"")))
                .andExpect(content().string(not(containsString("Welcome,"))));
    }

    // Direct HTTP clients can omit fields even though the browser form requires them.
    @Test
    void rejectsMissingFields() throws Exception {
        mvc.perform(post("/login").param("username", "donghan")).andExpect(view().name("error-login"));
        mvc.perform(post("/login").param("password", "123")).andExpect(view().name("error-login"));
        mvc.perform(post("/login")).andExpect(view().name("error-login"));
    }
}
