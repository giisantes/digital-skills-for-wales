package com.team_proj.dsfw_team_proj.manager;

// --- CRITICAL IMPORTS ADDED BELOW ---
import com.team_proj.dsfw_team_proj.auth.UserEntity;
import com.team_proj.dsfw_team_proj.selfassessment.AssessmentSubmission;
import com.team_proj.dsfw_team_proj.selfassessment.AssessmentSubmissionRepository;
import com.team_proj.dsfw_team_proj.teams.TeamMembershipEntity;
import com.team_proj.dsfw_team_proj.teams.TeamMembershipRepository;
import com.team_proj.dsfw_team_proj.teams.TeamRole;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings; // For lenient settings
import org.mockito.quality.Strictness; // For strictness level

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any; // Helpful for generic matching
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ManagerServiceImplTest {

    @Mock
    private TeamMembershipRepository membershipRepository;

    @Mock
    private AssessmentSubmissionRepository submissionRepository;

    @InjectMocks
    private ManagerServiceImpl managerService;

    @Test
    @DisplayName("Should correctly calculate stats when some members have submitted")
    void testGetTeamStats() {
        // Arrange: Setup 2 fake users
        UserEntity user1 = new UserEntity(); user1.setId(1L);
        UserEntity user2 = new UserEntity(); user2.setId(2L);

        // Setup 2 fake memberships
        TeamMembershipEntity mem1 = new TeamMembershipEntity(); mem1.setUser(user1);
        TeamMembershipEntity mem2 = new TeamMembershipEntity(); mem2.setUser(user2);

        // Tell the Mock Repository to return our fake list
        when(membershipRepository.findAllByTeamId(1L))
                .thenReturn(Arrays.asList(mem1, mem2));

        // Setup a fake submission for User 1
        AssessmentSubmission sub1 = new AssessmentSubmission();
        sub1.setSubmittedAt(LocalDateTime.now()); // Ensure we have a date

        // Tell Submission Repository: User 1 HAS submitted
        when(submissionRepository.findByUserOrderBySubmittedAtDesc(user1))
                .thenReturn(List.of(sub1));

        // Tell Submission Repository: User 2 has NOT submitted
        when(submissionRepository.findByUserOrderBySubmittedAtDesc(user2))
                .thenReturn(Collections.emptyList());

        // Act: Call the real method
        Map<String, Object> stats = managerService.getTeamStats(1L);

        // Assert: Verify the math
        // total = 2, completed = 1, pending = 1
        assertEquals(2, stats.get("totalMembers"));

        // Note: The service returns 'long' for counts, so we cast expectation to 1L
        assertEquals(1L, stats.get("completedAssessments"));
        assertEquals(1L, stats.get("pendingAssessments"));
    }

    @Test
    @DisplayName("Should return zero stats when team has no members")
    void testGetTeamStats_EmptyTeam() {
        // Arrange: Repository returns an empty list for Team #99
        when(membershipRepository.findAllByTeamId(99L))
                .thenReturn(Collections.emptyList());

        // Act
        Map<String, Object> stats = managerService.getTeamStats(99L);

        // Assert: Everything should be zero
        assertEquals(0, stats.get("totalMembers"), "Total members should be 0");
        assertEquals(0L, stats.get("completedAssessments"), "Completed should be 0");
        assertEquals(0L, stats.get("pendingAssessments"), "Pending should be 0");
    }

    @Test
    @DisplayName("Should count all assessments as pending when no members have submitted")
    void testGetTeamStats_NoSubmissions() {
        // Arrange: Setup 2 users
        UserEntity user1 = new UserEntity(); user1.setId(10L);
        UserEntity user2 = new UserEntity(); user2.setId(20L);

        TeamMembershipEntity mem1 = new TeamMembershipEntity(); mem1.setUser(user1);
        TeamMembershipEntity mem2 = new TeamMembershipEntity(); mem2.setUser(user2);

        // Repo returns 2 members
        when(membershipRepository.findAllByTeamId(1L))
                .thenReturn(Arrays.asList(mem1, mem2));

        // Repo returns EMPTY lists for submissions (using 'any()' to cover all users)
        when(submissionRepository.findByUserOrderBySubmittedAtDesc(any(UserEntity.class)))
                .thenReturn(Collections.emptyList());

        // Act
        Map<String, Object> stats = managerService.getTeamStats(1L);

        // Assert
        assertEquals(2, stats.get("totalMembers"));
        assertEquals(0L, stats.get("completedAssessments"), "Should have 0 completed");
        assertEquals(2L, stats.get("pendingAssessments"), "Should have 2 pending");
    }

    @Test
    @DisplayName("Should return member details with correct submission dates")
    void testGetTeamMembers() {
        // --- ARRANGE ---
        // 1. Create User A (Has submitted)
        UserEntity userA = new UserEntity();
        userA.setId(101L);
        userA.setFirstName("Alice");
        userA.setLastName("Wonder");

        TeamMembershipEntity memA = new TeamMembershipEntity();
        memA.setUser(userA);
        memA.setRole(TeamRole.MEMBER); // Ensure TeamRole enum exists in your project

        // 2. Create User B (Has NOT submitted)
        UserEntity userB = new UserEntity();
        userB.setId(102L);
        userB.setFirstName("Bob");
        userB.setLastName("Builder");

        TeamMembershipEntity memB = new TeamMembershipEntity();
        memB.setUser(userB);
        memB.setRole(TeamRole.MANAGER);

        // Mock the team lookup to return these two
        when(membershipRepository.findAllByTeamId(1L)).thenReturn(Arrays.asList(memA, memB));

        // 3. Mock Submissions
        // User A has a submission yesterday
        AssessmentSubmission subA = new AssessmentSubmission();
        LocalDateTime subDate = LocalDateTime.now().minusDays(1);
        subA.setSubmittedAt(subDate);

        when(submissionRepository.findByUserOrderBySubmittedAtDesc(userA))
                .thenReturn(List.of(subA));

        // User B has NO submissions
        when(submissionRepository.findByUserOrderBySubmittedAtDesc(userB))
                .thenReturn(Collections.emptyList());

        // --- ACT ---
        List<TeamMemberDTO> result = managerService.getTeamMembers(1L);

        // --- ASSERT ---
        assertEquals(2, result.size());

        // Check User A (Alice)
        TeamMemberDTO dtoA = result.get(0);
        assertEquals("Alice Wonder", dtoA.getName()); // Verifies name concatenation
        assertEquals("MEMBER", dtoA.getRole());
        assertEquals(subDate, dtoA.getLastSubmissionDate()); // Should have a date

        // Check User B (Bob)
        TeamMemberDTO dtoB = result.get(1);
        assertEquals("Bob Builder", dtoB.getName());
        assertEquals("MANAGER", dtoB.getRole());
        assertEquals(null, dtoB.getLastSubmissionDate()); // Should be null (the logic we are testing)
    }
    @Test
    @DisplayName("Should return empty list for skill gaps (Placeholder)")
    void testGetSkillGaps() {
        // Act
        List<Map<String, Object>> gaps = managerService.getSkillGaps(1L);

        // Assert
        assertEquals(0, gaps.size(), "Skill gaps should currently be empty");
    }
}