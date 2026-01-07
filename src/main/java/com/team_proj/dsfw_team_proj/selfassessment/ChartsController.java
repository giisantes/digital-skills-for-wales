package com.team_proj.dsfw_team_proj.selfassessment;

import com.team_proj.dsfw_team_proj.teams.TeamService;
import com.team_proj.dsfw_team_proj.manager.TeamMemberDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/charts")
public class ChartsController {

    private final SelfAssessmentService selfAssessmentService;
    private final TeamService teamService;

    @Autowired
    public ChartsController(SelfAssessmentService selfAssessmentService, TeamService teamService) {
        this.selfAssessmentService = selfAssessmentService;
        this.teamService = teamService;
    }

    @GetMapping("/team-averages")
    public ResponseEntity<ChartDataDTO> getTeamAverages(@RequestParam Long teamId) {
        List<TeamMemberDTO> members = teamService.getTeamMembers(teamId);
        List<AssessmentSubmission> latestSubmissions = new ArrayList<>();

        for (TeamMemberDTO member : members) {
            AssessmentSubmission submission = selfAssessmentService.getLatestSubmission(member.getUserId());
            if (submission != null) {
                latestSubmissions.add(submission);
            }
        }

        if (latestSubmissions.isEmpty()) {
            return ResponseEntity.ok(ChartDataDTO.builder()
                    .labels(Collections.emptyList())
                    .datasets(Collections.emptyList())
                    .build());
        }

        Map<String, List<Integer>> categoryScores = new HashMap<>();

        for (AssessmentSubmission submission : latestSubmissions) {
            for (AssessmentResponse response : submission.getResponses()) {

                if (response.getSkill() != null && response.getSkill().getCategory() != null) {
                    Category category = response.getSkill().getCategory();
                    categoryScores.computeIfAbsent(category.getName(), k -> new ArrayList<>())
                            .add(response.getScore());
                }
            }
        }

        List<String> labels = new ArrayList<>(categoryScores.keySet());
        List<Double> data = new ArrayList<>();

        for (String label : labels) {
            List<Integer> scores = categoryScores.get(label);
            double average = scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            data.add(average);
        }

        ChartDataDTO.Dataset dataset = ChartDataDTO.Dataset.builder()
                .label("Team Average")
                .data(data)
                .backgroundColor("rgba(54, 162, 235, 0.5)")
                .borderColor("rgba(54, 162, 235, 1)")
                .borderWidth(1)
                .build();

        return ResponseEntity.ok(ChartDataDTO.builder()
                .labels(labels)
                .datasets(Collections.singletonList(dataset))
                .build());
    }

    @GetMapping("/individual-averages")
    public ResponseEntity<ChartDataDTO> getIndividualAverages(@RequestParam Long userId) {
        AssessmentSubmission submission = selfAssessmentService.getLatestSubmission(userId);

        if (submission == null) {
            return ResponseEntity.ok(ChartDataDTO.builder()
                    .labels(Collections.emptyList())
                    .datasets(Collections.emptyList())
                    .build());
        }

        Map<String, List<Integer>> categoryScores = new HashMap<>();

        for (AssessmentResponse response : submission.getResponses()) {
            if (response.getSkill() != null && response.getSkill().getCategory() != null) {
                Category category = response.getSkill().getCategory();
                categoryScores.computeIfAbsent(category.getName(), k -> new ArrayList<>())
                        .add(response.getScore());
            }
        }

        List<String> labels = new ArrayList<>(categoryScores.keySet());
        List<Double> data = new ArrayList<>();

        for (String label : labels) {
            List<Integer> scores = categoryScores.get(label);
            double average = scores.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);
            data.add(average);
        }

        ChartDataDTO.Dataset dataset = ChartDataDTO.Dataset.builder()
                .label("Individual Results")
                .data(data)
                .backgroundColor("rgba(75, 192, 192, 0.5)")
                .borderColor("rgba(75, 192, 192, 1)")
                .borderWidth(1)
                .build();

        return ResponseEntity.ok(ChartDataDTO.builder()
                .labels(labels)
                .datasets(Collections.singletonList(dataset))
                .build());
    }
}