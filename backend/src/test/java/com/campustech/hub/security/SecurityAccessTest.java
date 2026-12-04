package com.campustech.hub.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.campustech.hub.config.PasswordEncoderConfig;
import com.campustech.hub.config.SecurityConfig;
import com.campustech.hub.controller.AuthController;
import com.campustech.hub.controller.EnrollmentController;
import com.campustech.hub.controller.UserController;
import com.campustech.hub.controller.WorkshopController;
import com.campustech.hub.service.AuthService;
import com.campustech.hub.service.EnrollmentService;
import com.campustech.hub.service.UserService;
import com.campustech.hub.service.WorkshopService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies role-based access rules and standardized JSON error responses across controllers.
 */
@WebMvcTest(
        controllers = {
            AuthController.class,
            UserController.class,
            WorkshopController.class,
            EnrollmentController.class
        })
@Import({SecurityConfig.class, PasswordEncoderConfig.class, JwtService.class})
class SecurityAccessTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private CustomUserDetailsService userDetailsService;
    @MockitoBean private AuthService authService;
    @MockitoBean private UserService userService;
    @MockitoBean private WorkshopService workshopService;
    @MockitoBean private EnrollmentService enrollmentService;

    @Test
    void unauthenticatedRequestToProtectedEndpointReturns401Json() throws Exception {
        mockMvc.perform(get("/api/workshops"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/workshops"));
    }

    @Test
    @WithMockUser(username = "user@campustech.edu", roles = "USER")
    void userRoleCannotCreateUsersOrWorkshopsReturns403Json() throws Exception {
        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"name":"Test","email":"t@campus.edu","password":"secret123","role":"USER"}
                                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/workshops/1/enrollments"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "admin@campustech.edu", roles = "ADMIN")
    void adminRoleCannotUseUserEnrollmentEndpointsReturns403Json() throws Exception {
        mockMvc.perform(post("/api/workshops/1/enroll"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/enrollments/my"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "user@campustech.edu", roles = "USER")
    void authenticatedUserCanListWorkshops() throws Exception {
        when(workshopService.listWorkshops(null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/workshops"))
                .andExpect(status().isOk());
    }
}
