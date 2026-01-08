package com.team_proj.dsfw_team_proj.admin;

import com.team_proj.dsfw_team_proj.selfassessment.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RecommendationServiceImpl implements RecommendationService {

    private final SkillRepository skillRepository;
    private final SkillRecommendationRepository recommendationRepository;

    public RecommendationServiceImpl(SkillRepository skillRepository,
                                     SkillRecommendationRepository recommendationRepository) {
        this.skillRepository = skillRepository;
        this.recommendationRepository = recommendationRepository;
    }

    @Override
    public void saveRecommendations(Long skillId, Map<String, List<String>> map) {
        SkillsEntity skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new EntityNotFoundException("Skill not found: " + skillId));

        skill.getRecommendations().clear();

        map.forEach((condition, urls) -> {
            for (String url : urls) {
                if (url == null || url.trim().isEmpty()) continue;

                SkillRecommendation rec = new SkillRecommendation();
                rec.setSkill(skill); // Link child to parent
                rec.setConditionKey(condition);
                rec.setRecommendedUrl(url.trim());

                skill.getRecommendations().add(rec);
            }
        });

        skillRepository.save(skill);
    }

    @Override
    public Map<String, String> getRecommendations(Long skillId) {
        Map<String, String> result = new LinkedHashMap<>();
        recommendationRepository.findBySkillId(skillId)
                .forEach(r -> result.put(r.getConditionKey(), r.getRecommendedUrl()));
        return result;
    }
}