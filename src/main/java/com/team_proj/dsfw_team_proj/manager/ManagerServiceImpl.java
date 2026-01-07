package com.team_proj.dsfw_team_proj.manager;

import com.team_proj.dsfw_team_proj.selfassessment.AssessmentSubmission;
import com.team_proj.dsfw_team_proj.selfassessment.AssessmentSubmissionRepository;
import com.team_proj.dsfw_team_proj.teams.TeamMembershipEntity;
import com.team_proj.dsfw_team_proj.teams.TeamMembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ManagerServiceImpl implements ManagerService {

    @Autowired
    private TeamMembershipRepository membershipRepository;

    @Autowired
    private AssessmentSubmissionRepository submissionRepository;

    @Override
    public List<TeamMemberDTO> getTeamMembers(Long teamId) {
        List<TeamMembershipEntity> memberships = membershipRepository.findAllByTeamId(teamId);

        return memberships.stream().map(m -> {

            List<AssessmentSubmission> submissions = submissionRepository.findByUserOrderBySubmittedAtDesc(m.getUser());
            LocalDateTime lastSubmissionDate = null;

            if (!submissions.isEmpty()) {
                lastSubmissionDate = submissions.get(0).getSubmittedAt();
            }

            return new TeamMemberDTO(
                    m.getUser().getId(),
                    m.getUser().getFirstName() + " " + m.getUser().getLastName(),
                    m.getRole().name(),
                    lastSubmissionDate
            );
        }).collect(Collectors.toList());
    }

    public Map<String, Object> getTeamStats(Long teamId){
        Map<String,Object> stats = new HashMap<>();
        List<TeamMembershipEntity> memberships = membershipRepository.findAllByTeamId(teamId);
        int totalMembers = memberships.size();
        stats.put("totalMembers", totalMembers);

        long completedCount = memberships.stream()
                .filter(m -> !submissionRepository.findByUserOrderBySubmittedAtDesc(m.getUser()).isEmpty())
                .count();

        stats.put("completedAssessments", completedCount);
        stats.put("pendingAssessments", totalMembers - completedCount);
        stats.put("averageScore", 0); // Placeholder: implement average calculation if needed
        return stats;
    }

    public List<Map<String, Object>> getSkillGaps(Long teamId){

        List<Map<String, Object>> gaps = new ArrayList<>();
        return gaps;
    }
}