package com.team_proj.dsfw_team_proj.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void unauthenticatedUserCannotAccessTeamCreation() throws Exception {
        mockMvc.perform(get("/teams/create"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotPostToCreateTeam() throws Exception {
        mockMvc.perform(post("/teams/create")
                        .param("teamName", "Test Team")
                        .param("description", "testing")
                        .param("password", "password123")
                        .param("passwordConfirm", "password123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotJoinTeamEvenWithValidCode() throws Exception {
        mockMvc.perform(post("/teams/join")
                        .param("joinCode", "VALIDCODE")
                        .param("password", "password123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotAccessMyTeamsPage() throws Exception {
        mockMvc.perform(get("/my-teams"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotAccessManagerDashboard() throws Exception {
        mockMvc.perform(get("/manager/homepage/**"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotViewSelfAssessmentAPI() throws Exception {
        mockMvc.perform(get("/api/self-assessment"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotViewSelfAssessmentPage() throws Exception {
        mockMvc.perform(get("/self-assessments/view"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void unauthenticatedUserCannotSubmitSelfAssessment() throws Exception {
        mockMvc.perform(get("/self-assessments/submit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void allUsersCanAccessLoginPage() throws Exception {
         mockMvc.perform(get("/login"))
                 .andExpect(status().isOk());
    }

    @Test
    public void testSignupPageIsPublic() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk());
    }

    @Test
    public void testHomePageIsAccessibleToUnauthenticatedUsers() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk());
    }

    @Test
    public void authenticatedUsersCanAccessHomePage() throws Exception {
        mockMvc.perform(get("/home")
                        .param("user", "user")
                        .param("password", "password")
                        .param("role", "USER")
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    public void unauthenticatedUsersCannotAccessAdminPage() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void authenticatedUsersCannotAccessAdminPage() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    public void unauthenticatedUsersCannotViewNotifications() throws Exception {
        mockMvc.perform(get("/notification"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    public void authenticatedUsersCannotAccessAdminPages() throws Exception {
        mockMvc.perform(get("/admin/**")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isForbidden());
    }
}