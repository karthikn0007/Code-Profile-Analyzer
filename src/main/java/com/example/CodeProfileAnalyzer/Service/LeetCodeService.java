package com.example.CodeProfileAnalyzer.Service;

import com.example.CodeProfileAnalyzer.Model.LeetCodeProfile;
import com.example.CodeProfileAnalyzer.Repository.LeetCodeProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class LeetCodeService {

    private static final String API_URL = "https://leetcode.com/graphql";
    private final LeetCodeProfileRepository repo;

    public LeetCodeService(LeetCodeProfileRepository repo) {
        this.repo = repo;
    }

    public LeetCodeProfile fetchAndSave(String username) {

        String query = """
        {
          matchedUser(username: "%s") {
            username
            profile {
              realName
              ranking
            }
            contributions {
              points
            }
            submitStatsGlobal {
              acSubmissionNum {
                difficulty
                count
              }
            }
         
            languageProblemCount {
               languageName
               problemsSolved
              }
          }
        }
        """.formatted(username);

        Map<String,Object> body = Map.of("query", query);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        RestTemplate rest = new RestTemplate();
        HttpEntity<Map<String,Object>> req = new HttpEntity<>(body, headers);

        String json = rest.postForObject(API_URL, req, String.class);

        // parse JSON
        ObjectMapper mapper = new ObjectMapper();

        JsonNode root;
        try {
            root = mapper.readTree(json)
                    .path("data")
                    .path("matchedUser");
            if (root.isMissingNode() || root.isNull()) {
                throw new RuntimeException("Invalid LeetCode username");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LeetCode response", e);
        }

        String realName = root.path("profile").path("realName").asText(null);
        StringBuilder languages = new StringBuilder();

        for (JsonNode lang : root.path("languageProblemCount")) {
            String langName = lang.path("languageName").asText();
            if (!langName.isEmpty()) {
                if (languages.length() > 0) languages.append(", ");
                languages.append(langName);
            }
        }

//        StringBuilder skills = new StringBuilder();
//
//        for (JsonNode skill : root.path("profile").path("skillTags")) {
//            String skillName = skill.path("name").asText();
//            if (!skillName.isEmpty()) {
//                if (skills.length() > 0) skills.append(", ");
//                skills.append(skillName);
//            }
//        }

        int contribution = root.path("contributions").path("points").asInt();
        int ranking = root.path("profile").path("ranking").asInt();

        var stats = root.path("submitStatsGlobal").path("acSubmissionNum");

        int totalSolved = 0, easy=0, medium=0, hard=0;

        for (var node : stats) {
            String d = node.path("difficulty").asText();
            int c = node.path("count").asInt();

            switch (d) {
                case "All" -> totalSolved = c;
                case "Easy" -> easy = c;
                case "Medium" -> medium = c;
                case "Hard" -> hard = c;
            }
        }

        // save or update
        LeetCodeProfile p = repo
                .findByUsername(username)
                .orElse(new LeetCodeProfile());

        p.setUsername(username);
        p.setTotalSolved(totalSolved);
        p.setEasySolved(easy);
        p.setMediumSolved(medium);
        p.setHardSolved(hard);
        p.setRanking(ranking);
        p.setName(realName);
        p.setLeetcodeLanguages(languages.toString());
//        p.setSkills(skills.toString());
        p.setContributionPoints(contribution);
        p.setLastUpdated(LocalDateTime.now());

        return repo.save(p);
    }

    public LeetCodeProfile getProfile(String username) {
        return repo.findByUsername(username)
                .orElse(null);
    }

    public List<LeetCodeProfile> getRecentProfiles() {
        return repo.findAllByOrderByIdDesc();
    }

}