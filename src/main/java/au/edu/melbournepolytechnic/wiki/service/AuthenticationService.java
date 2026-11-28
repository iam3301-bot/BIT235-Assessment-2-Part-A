// Donghan Shi | Student ID: S1580675
// The service package holds the login decision independently of HTTP and HTML.
package au.edu.melbournepolytechnic.wiki.service;

// Import the credential lookup and Spring's marker for service classes.
import au.edu.melbournepolytechnic.wiki.repository.AdministratorRepository;
import org.springframework.stereotype.Service;

// Register the validation logic as a Spring-managed service.
@Service
public class AuthenticationService {

    // A final reference keeps the same repository for the lifetime of this service.
    private final AdministratorRepository repository;

    // Spring supplies the repository through this class's single constructor.
    public AuthenticationService(AdministratorRepository repository) {
        this.repository = repository;
    }

    // Return true only when the supplied username identifies an account with this exact password.
    public boolean authenticate(String username, String password) {
        // filter keeps a found password only if it matches; an empty result means login failed.
        return repository.findPasswordByUsername(username)
                .filter(storedPassword -> storedPassword.equals(password))
                .isPresent();
    }
}
