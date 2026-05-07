package com.team_proj.dsfw_team_proj.selfassessment;
import com.team_proj.dsfw_team_proj.auth.UserEntity;
import com.team_proj.dsfw_team_proj.auth.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.team_proj.dsfw_team_proj.selfassessment.AssessmentResponseRepository;

@Service
public class SelfAssessmentServiceImpl implements SelfAssessmentService {


    private final CategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final AssessmentSubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final AssessmentResponseRepository assessmentResponseRepository;

    public SelfAssessmentServiceImpl(CategoryRepository categoryRepository, SkillRepository skillRepository, AssessmentSubmissionRepository submissionRepository, UserRepository userRepository, AssessmentResponseRepository assessmentResponseRepository) {
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.assessmentResponseRepository = assessmentResponseRepository;
    }



    private UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByEmail(username);
    }


    @Override
    public Map<Category, List<SkillsEntity>> getAssessmentData() {
        List<SkillsEntity> allSkills = skillRepository.findByIsActiveTrueAndCategory_IsActiveTrueOrderByCategoryIdAsc();

        return allSkills.stream().collect(Collectors.groupingBy(SkillsEntity::getCategory, LinkedHashMap::new, Collectors.toList()));
    }

    @Override
    @Transactional
    public void saveSubmission(Map<Long, Integer> userAnswers) {

        AssessmentSubmission submission = new AssessmentSubmission();
        submission.setUser(getCurrentUser());

        AssessmentSubmission savedSubmission = submissionRepository.save(submission);

        List<AssessmentResponse> responseList = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : userAnswers.entrySet()) {
            Long skillId = entry.getKey();
            Integer score = entry.getValue();

            SkillsEntity skill = skillRepository.findById(skillId).orElse(null);

            if (skill != null) {
                AssessmentResponse response = new AssessmentResponse();
                response.setSkill(skill);
                response.setScore(score);
                response.setSubmission(savedSubmission);

                responseList.add(response);
            }
        }
        // the optimisation: Explicitly batch save all responses at once
        assessmentResponseRepository.saveAll(responseList);
    }

    @Override
    public List<AssessmentSubmission> getAllSubmissions() {
        UserEntity currentUser = getCurrentUser();
        return submissionRepository.findByUserOrderBySubmittedAtDesc(currentUser);
    }

}