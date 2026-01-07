package com.team_proj.dsfw_team_proj.teams;

import com.team_proj.dsfw_team_proj.auth.UserEntity;
import com.team_proj.dsfw_team_proj.auth.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TeamMembershipRepositoryTest {

    @Autowired
    private TeamMembershipRepository membershipRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Should save and retrieve a team membership")
    void testSaveAndFindMembership() {
        // 1. Create and Save a User
        UserEntity user = new UserEntity();
        user.setEmail("testmember@cardiff.ac.uk");
        user.setPassword("password123");
        user.setFirstName("Test");
        user.setLastName("User");
        user = userRepository.save(user);

        // 2. Create and Save a Team
        TeamEntity team = new TeamEntity();
        team.setTeamName("JUnit Team");
        team.setJoinCode("JUNIT99");
        team.setDescription("A test team");
        team.setPassword("hashedPassword123"); // <--- FIXED: Added Password
        team = teamRepository.save(team);

        // 3. Create the Membership Link
        TeamMembershipEntity membership = new TeamMembershipEntity();
        membership.setUser(user);
        membership.setTeam(team);
        membership.setRole(TeamRole.MEMBER);

        // Act: Save it
        TeamMembershipEntity saved = membershipRepository.save(membership);

        // Assert: Verify it has an ID and can be found
        assertNotNull(saved.getId(), "Saved membership should have an ID");

        Optional<TeamMembershipEntity> found = membershipRepository.findById(saved.getId());
        assertTrue(found.isPresent(), "Should find the membership in DB");
        assertEquals("testmember@cardiff.ac.uk", found.get().getUser().getEmail());
    }

    @Test
    @DisplayName("Should delete membership (Leave Team scenario)")
    void testDeleteMembership() {
        // Setup User
        UserEntity user = new UserEntity();
        user.setEmail("leaver@cardiff.ac.uk");
        user.setPassword("pass");
        user.setFirstName("Leaver");
        user.setLastName("Person");
        user = userRepository.save(user);

        // Setup Team
        TeamEntity team = new TeamEntity();
        team.setTeamName("Leaver Team");
        team.setJoinCode("LEAVE1");
        team.setPassword("hashedPassword123"); // <--- FIXED: Added Password
        team = teamRepository.save(team);

        TeamMembershipEntity membership = new TeamMembershipEntity();
        membership.setUser(user);
        membership.setTeam(team);
        membership.setRole(TeamRole.MEMBER);
        TeamMembershipEntity saved = membershipRepository.save(membership);

        // Act: Delete
        membershipRepository.delete(saved);

        // Assert: It should be gone
        Optional<TeamMembershipEntity> found = membershipRepository.findById(saved.getId());
        assertFalse(found.isPresent(), "Membership should be deleted");
    }

    @Test
    @DisplayName("Should find all memberships for a specific team")
    void testFindAllByTeamId() {
        // 1. Setup a Team
        TeamEntity team = new TeamEntity();
        team.setTeamName("Dev Team");
        team.setJoinCode("DEV001");
        team.setPassword("pass");
        team = teamRepository.save(team);

        // 2. Add 2 Users to this Team
        UserEntity user1 = userRepository.save(createUser("u1@test.com", "User", "One"));
        UserEntity user2 = userRepository.save(createUser("u2@test.com", "User", "Two"));

        saveMembership(user1, team);
        saveMembership(user2, team);

        // 3. Act: Find by Team ID
        var members = membershipRepository.findAllByTeamId(team.getId());

        // 4. Assert
        assertEquals(2, members.size(), "Should find exactly 2 members");
    }

    // Helper methods to keep code clean
    private UserEntity createUser(String email, String first, String last) {
        UserEntity u = new UserEntity();
        u.setEmail(email);
        u.setPassword("pass");
        u.setFirstName(first);
        u.setLastName(last);
        return u;
    }

    private void saveMembership(UserEntity user, TeamEntity team) {
        TeamMembershipEntity m = new TeamMembershipEntity();
        m.setUser(user);
        m.setTeam(team);
        m.setRole(TeamRole.MEMBER);
        membershipRepository.save(m);
    }
}