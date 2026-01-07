package com.team_proj.dsfw_team_proj.admin;

import com.team_proj.dsfw_team_proj.selfassessment.Category;
import com.team_proj.dsfw_team_proj.selfassessment.CategoryRepository;
import com.team_proj.dsfw_team_proj.selfassessment.SkillsEntity;
import com.team_proj.dsfw_team_proj.selfassessment.SkillRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RecommendationServiceIntegrationTest {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Test
    @DisplayName("Should retrieve saved recommendations successfully")
    void testGetRecommendations() {

        Category category = new Category();
        category.setName("Retrieval Test " + UUID.randomUUID());
        category = categoryRepository.save(category);

        SkillsEntity skill = new SkillsEntity();
        skill.setName("Retrieval Skill");
        skill.setCategory(category);
        skill = skillRepository.save(skill);

        Map<String, List<String>> initial = new HashMap<>();
        initial.put("YOUTUBE", List.of("http://youtube.com/test"));

        recommendationService.saveRecommendations(skill.getId(), initial);
        Map<String, String> result = recommendationService.getRecommendations(skill.getId());

        assertEquals("http://youtube.com/test", result.get("YOUTUBE"));
    }

   //Handle Non-Existent ID (Edge Case)
    @Test
    @DisplayName("Should return empty/null when skill ID does not exist")
    void testGetNonExistentRecommendations() {

        Long nonExistentId = -999L;

        Map<String, String> result = recommendationService.getRecommendations(nonExistentId);

        assertTrue(result == null || result.isEmpty(), "Should return empty result for unknown ID");
    }
}