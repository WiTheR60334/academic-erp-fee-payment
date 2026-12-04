package com.erp.feepayment.security;

import com.erp.feepayment.entity.Student;
import com.erp.feepayment.entity.User;
import com.erp.feepayment.enums.Role;
import com.erp.feepayment.repository.StudentRepository;
import com.erp.feepayment.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * Fires after Google successfully authenticates the user. Because the
 * project requires separate Admin / Normal-User Google accounts rather than
 * a single OAuth app role claim, role assignment here is "provision on first
 * login, read thereafter":
 *   - If the email already exists as an app_user, use its stored role.
 *   - If not, and the email matches a known Student record, auto-provision
 *     as STUDENT linked to that roll number.
 *   - Otherwise it is provisioned as ADMIN (Accounts dept employee) IF the
 *     email is present in the configured admin allow-list; else login is
 *     rejected with a clear error (no silent privilege grant).
 *
 * This keeps RBAC enforced server-side and prevents a student email from
 * ever being escalated to Admin just by calling the OAuth endpoint.
 */
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final JwtService jwtService;

    @Value("${app.oauth.admin-emails}")
    private String adminEmailsCsv;

    @Value("${app.frontend.redirect-url}")
    private String frontendRedirectUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null) {
            response.sendRedirect(frontendRedirectUrl + "?error=no_email_from_google");
            return;
        }

        Optional<User> existing = userRepository.findByEmail(email);
        User user;

        if (existing.isPresent()) {
            user = existing.get();

            if (!user.getEnabled()) {
                response.sendRedirect(frontendRedirectUrl + "?error=account_disabled");
                return;
            }

            // Keep the student account name synchronized with the student record.
            if (user.getRole() == Role.STUDENT && user.getRollNumber() != null) {
                Optional<Student> linkedStudent =
                        studentRepository.findById(user.getRollNumber());

                if (linkedStudent.isPresent()) {
                    String studentName = linkedStudent.get().getFullName();

                    if (!studentName.equals(user.getFullName())) {
                        user.setFullName(studentName);
                        user = userRepository.save(user);
                    }
                }
            }
        } else {
            user = provisionNewUser(email, name);
            if (user == null) {
                response.sendRedirect(frontendRedirectUrl + "?error=email_not_registered");
                return;
            }
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        response.sendRedirect(frontendRedirectUrl + "?token=" + token);
    }

    private User provisionNewUser(String email, String name) {
        Optional<Student> matchingStudent = studentRepository.findAll().stream()
                .filter(s -> s.getEmail().equalsIgnoreCase(email))
                .findFirst();

        if (matchingStudent.isPresent()) {
            User newUser = User.builder()
                    .email(email)
                    .fullName(matchingStudent.get().getFullName())
                    .role(Role.STUDENT)
                    .rollNumber(matchingStudent.get().getRollNumber())
                    .enabled(true)
                    .build();
            return userRepository.save(newUser);
        }

        boolean isAllowListedAdmin = adminEmailsCsv != null &&
                java.util.Arrays.stream(adminEmailsCsv.split(","))
                        .map(String::trim)
                        .anyMatch(e -> e.equalsIgnoreCase(email));

        if (isAllowListedAdmin) {
            User newUser = User.builder()
                    .email(email)
                    .fullName(name != null ? name : email)
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            return userRepository.save(newUser);
        }

        return null; // Not a known student and not an allow-listed admin -> reject
    }
}
