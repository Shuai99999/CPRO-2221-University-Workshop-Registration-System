package org.example.cpro2221universityworkshopregistrationsystem;

import org.example.cpro2221universityworkshopregistrationsystem.model.User;
import org.example.cpro2221universityworkshopregistrationsystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class SecurityWebMvcIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void homeIsPublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void adminWorkshopsRedirectsWhenAnonymous() throws Exception {
        mockMvc.perform(get("/admin/workshops").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void adminWorkshopsOkForAdmin() throws Exception {
        mockMvc.perform(get("/admin/workshops")
                        .accept(MediaType.TEXT_HTML)
                        .with(user("admin@test.local").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminWorkshopsForbiddenForAttendee() throws Exception {
        mockMvc.perform(get("/admin/workshops")
                        .accept(MediaType.TEXT_HTML)
                        .with(user("attendee@test.local").roles("ATTENDEE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void publicWorkshopsApiReturnsOkJson() throws Exception {
        mockMvc.perform(get("/api/v1/workshops").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void apiLoginWrongPasswordReturns401() throws Exception {
        User u = new User();
        u.setName("Api Login Test");
        u.setEmail("api-login-401@test.local");
        u.setPassword_hash(passwordEncoder.encode("CorrectPass9"));
        u.setRole("ATTENDEE");
        userRepository.save(u);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"api-login-401@test.local\",\"password\":\"WrongPass9\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Invalid email or password")));
    }

    @Test
    void myRegistrationsRedirectsWhenAnonymous() throws Exception {
        mockMvc.perform(get("/my/registrations").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void registerDuplicateEmailShowsMessage() throws Exception {
        String email = "dup-integration@test.local";
        mockMvc.perform(post("/register")
                        .param("name", "First User")
                        .param("email", email)
                        .param("password", "password12")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/register")
                        .param("name", "Second User")
                        .param("email", email)
                        .param("password", "password12")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Email already exists")));
    }
}
