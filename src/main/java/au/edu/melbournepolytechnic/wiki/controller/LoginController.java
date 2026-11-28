// Donghan Shi | Student ID: S1580675
// The controller package handles browser requests and prepares values for the views.
package au.edu.melbournepolytechnic.wiki.controller;

// Import the authentication logic, Spring's controller marker, model and request annotations.
import au.edu.melbournepolytechnic.wiki.service.AuthenticationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// A controller returns logical view names that Thymeleaf resolves to HTML templates.
@Controller
public class LoginController {

    // Keep the Spring-managed service available to the POST handler.
    private final AuthenticationService authenticationService;

    // Spring injects the service; this assignment stores it for later requests.
    public LoginController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    // Both the home address and the explicit login address open the same form.
    @GetMapping({"/", "/login"})
    public String showLogin() {
        // Select templates/login.html for rendering.
        return "login";
    }

    // A form submission to /login is handled separately from a GET to the same address.
    @PostMapping("/login")
    public String submitLogin(
            // Bind both named form fields. An omitted field arrives as null and fails validation.
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "password", required = false) String password,
            // Spring supplies a model for values that the selected template can display.
            Model model) {
        // Ask the service to validate both fields before choosing a view.
        if (authenticationService.authenticate(username, password)) {
            // Put only the authenticated name into the model and render the welcome message.
            model.addAttribute("username", username);
            return "welcome";
        }
        // Give the error view one message for all invalid credentials and allow a fresh attempt.
        model.addAttribute("errorMessage", "The username or password is incorrect.");
        return "error-login";
    }
}
