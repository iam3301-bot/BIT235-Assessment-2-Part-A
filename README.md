Donghan Shi | Student ID: S1580675

# BIT235 Assessment 2, Part A — Wiki Administrator Login

This Spring Boot application checks one administrator account and displays a welcome page or a retry page. The account is stored in memory as required by the Part A brief [1].

## Run from source

1. Install a JDK (Java 17 or 21) and Apache Maven 3.9.x. Extract the project and open a terminal in the folder containing `pom.xml`.
2. Run `mvn clean verify` to compile the project, run its tests and build the executable JAR. The first build needs internet access to download the Maven dependencies.
3. Run `java -jar target/wiki-admin-login-1.0.0.jar` and open <http://localhost:8080/>. Keep the terminal open during the demonstration. Press Ctrl+C to stop the server.

If you have the separately supplied demonstration JAR, open a terminal in its download folder and run `java -jar wiki-admin-login-1.0.0.jar`. This launches the same application with Java 17 or 21 and needs no Maven or database setup.

## Demonstrate the two outcomes

| Step | Action | Expected result |
| --- | --- | --- |
| 1 | Open the home address. | The Administrator login form displays Username, Password and Login. Typed passwords are masked. |
| 2 | Submit `donghan` with password `124`. | The page says “Login unsuccessful” and “The username or password is incorrect.” |
| 3 | Select **Try again**. Submit `donghan` with password `123`. | The heading reads “Welcome, donghan!” |
| 4 | Select **Return to login**. Try `Donghan` with password `123`. | The uppercase D causes an exact-match failure. |

The project's JUnit tests use Spring MockMvc [4] to exercise both form addresses, successful and failed logins, and empty or omitted fields.

## Trace one login through the code

| Location | Responsibility |
| --- | --- |
| `WikiApplication.java` | Starts Spring Boot. The application class sits above the other packages so component scanning finds the controller, service and repository. |
| `templates/login.html` | Submits a POST to `/login`. The input names are `username` and `password`. Both fields are required in the browser. |
| `controller/LoginController.java` | `showLogin()` selects the form on GET. On POST, `@RequestParam` binds the two form fields to `submitLogin(...)`, which asks the service to authenticate them [2]. |
| `service/AuthenticationService.java` | Looks up the supplied username and uses `filter` to retain the stored password only when it equals the submitted one. `isPresent()` converts the result to true or false. |
| `repository/AdministratorRepository.java` | Holds the one allowed account. `findPasswordByUsername` returns an `Optional` containing the password for an exact username match, or an empty `Optional` for an unknown user. |
| `templates/welcome.html` and `templates/error-login.html` | The controller adds either `username` or `errorMessage` to Spring's per-request `Model`. Thymeleaf renders that value in the selected template and sends the result to the browser [3]. |

### Questions to practise before the demonstration

**What happens when the password is wrong but the username exists?** The repository finds the account. The service compares the submitted password with the stored value. A mismatch leaves the Optional empty, so the controller selects `error-login`.

**What if a request leaves out a field?** The HTML form normally prevents this. The controller also accepts missing parameters so the service can reject the request and display the same error page. Calling `equals` on the known stored string makes a missing input safe to compare.

**What does the model contain on a successful request?** The controller places the authenticated username in the model. Thymeleaf uses that value to render the greeting. The submitted password is never added to the model. Returning to the form starts another attempt.

**Why separate the service and repository?** The repository retrieves the stored password for a known username. The service makes the authentication decision. Changing the credential data source later would leave the form and its HTTP mappings intact.

## References and development assistance

[1] Melbourne Polytechnic. *BIT235 Assessment 2 – Part A – Admin Login – 2026 Sem 5*. Assignment tasks and comments, pp. 1–2; demonstration and marking rubric, pp. 3–4.

[2] Spring. *Spring Framework Reference: @RequestParam*. <https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestparam.html>

[3] Spring. *Serving Web Content with Spring MVC*. <https://spring.io/guides/gs/serving-web-content/>

[4] Spring. *Testing the Web Layer*. Used for background on Spring MVC request testing. <https://spring.io/guides/gs/testing-web/>

OpenAI ChatGPT assisted with drafting the Java implementation, templates, tests and these notes, and with checking the running application.
