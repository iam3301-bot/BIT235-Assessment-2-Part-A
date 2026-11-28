// Donghan Shi | Student ID: S1580675
// This package contains the source of the administrator account data.
package au.edu.melbournepolytechnic.wiki.repository;

// Optional represents a successful or missing lookup; @Repository makes this object injectable.
import java.util.Optional;
import org.springframework.stereotype.Repository;

// Spring manages this in-memory repository, which stores the one account required for Part A.
@Repository
public class AdministratorRepository {

    // These private class constants hold the only acceptable username and password.
    private static final String USERNAME = "donghan";
    private static final String PASSWORD = "123";

    // Only a known username has a corresponding stored password.
    public Optional<String> findPasswordByUsername(String username) {
        // Calling equals on the known value makes the comparison exact and safe for null input.
        if (USERNAME.equals(username)) {
            // Wrap the stored value to signal that the account exists.
            return Optional.of(PASSWORD);
        }
        // Signal a missing account so the service cannot accept the supplied password.
        return Optional.empty();
    }
}
