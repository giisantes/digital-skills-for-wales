package com.team_proj.dsfw_team_proj.teams;

import com.team_proj.dsfw_team_proj.auth.UserEntity;
import com.team_proj.dsfw_team_proj.manager.TeamMemberDTO;

import java.util.List;
import java.util.Optional;

public interface TeamService {
    TeamEntity createTeam(String teamName, String description, String password, UserEntity creator);
    void joinTeam(String joinCode, String password, UserEntity user);
    boolean isManager(UserEntity user, Long teamId);
    void deleteTeam(Long teamId);
    void leaveTeam(UserEntity user, Long teamId);
    void removeMember(UserEntity requester, Long teamId, Long userId);
    void updateTeamName(Long teamId, String newName, UserEntity user);
    void updateTeamDescription(Long teamId, String newDescription, UserEntity user);
    void changeTeamPassword(Long teamId, String currentPassword, String newPassword, UserEntity user);
    List<TeamMemberDTO> getTeamMembers(Long teamId);
}
