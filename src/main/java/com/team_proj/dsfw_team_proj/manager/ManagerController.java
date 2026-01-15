package com.team_proj.dsfw_team_proj.manager;

import com.team_proj.dsfw_team_proj.auth.UserEntity;
import com.team_proj.dsfw_team_proj.auth.UserService;
import com.team_proj.dsfw_team_proj.auth.UserRepository; // Added Import
import com.team_proj.dsfw_team_proj.teams.TeamEntity;
import com.team_proj.dsfw_team_proj.teams.TeamMembershipRepository;
import com.team_proj.dsfw_team_proj.teams.TeamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import com.team_proj.dsfw_team_proj.teams.TeamRepository;
import org.springframework.security.access.prepost.PreAuthorize;

import java.security.Principal;
import java.util.*;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final ManagerService managerService;
    private final TeamService teamService;
    private final UserService userService;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final TeamMembershipRepository teamMembershipRepository;

    public ManagerController(ManagerService managerService,
                             TeamService teamService,
                             UserService userService,
                             TeamRepository teamRepository,
                             UserRepository userRepository, TeamMembershipRepository teamMembershipRepository) {
        this.managerService = managerService;
        this.teamService = teamService;
        this.userService = userService;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.teamMembershipRepository = teamMembershipRepository;
    }

    @GetMapping("/overview/{teamId}")
    public String showManagerOverview(@PathVariable Long teamId, Model model, Principal principal) {

        UserEntity user = userService.findByEmail(principal.getName());

        if(!teamService.isManager(user,teamId)){
            return "redirect:/home";
        }

        List<TeamMemberDTO> members = managerService.getTeamMembers(teamId);

        TeamEntity team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        model.addAttribute("teamId", teamId);
        model.addAttribute("team", team);
        model.addAttribute("members", members);

        Map<String, Object> stats = managerService.getTeamStats(teamId);
        List<Map<String, Object>> skillGaps = managerService.getSkillGaps(teamId);

        model.addAttribute("stats", stats);
        model.addAttribute("skillGaps", skillGaps);

        return "manager/overview";
    }

    @GetMapping("individualReport/{teamId}/{userId}")
    public String showIndividualReport(@PathVariable Long teamId, @PathVariable Long userId, Model model, Principal principal) {

        UserEntity loggedInUser = userService.findByEmail(principal.getName());

        if(!teamService.isManager(loggedInUser,teamId)){
            return "redirect:/home";
        }

        TeamEntity team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        UserEntity targetMember = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isMember = teamMembershipRepository.existsByUserAndTeam(targetMember,team);
        if(!isMember){
            throw new RuntimeException("This user is not a member of this team");
        }
        model.addAttribute("team", team);
        model.addAttribute("teamId", teamId);
        model.addAttribute("userId", userId);

        model.addAttribute("memberName", targetMember.getFirstName() + " " + targetMember.getLastName());

        return "manager/individual-result-page";
    }

    @PreAuthorize("@teamService.isManager(#principal.name,#teamId)")
    @GetMapping("teamReport/{teamId}")
    public String showTeamReport(@PathVariable Long teamId, Model model, Principal principal) {

        TeamEntity team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        model.addAttribute("team", team);

        return "manager/team-result-page";
    }
}