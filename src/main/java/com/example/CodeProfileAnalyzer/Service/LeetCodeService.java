package com.example.CodeProfileAnalyzer.Service;

import com.example.CodeProfileAnalyzer.Model.LeetCodeProfile;
import com.example.CodeProfileAnalyzer.Repository.LeetCodeProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.time.LocalDateTime;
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
            contributions {
              points
            }
            profile {
              ranking
            }
            submitStatsGlobal {
              acSubmissionNum {
                difficulty
                count
              }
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

        // --- parse JSON (simplified using Jackson) ---
        ObjectMapper mapper = new ObjectMapper();

        JsonNode root;
        try {
            root = mapper.readTree(json)
                    .path("data")
                    .path("matchedUser");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse LeetCode response", e);
        }

//        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
//        var root = mapper.readTree(json)
//                .path("data")
//                .path("matchedUser");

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
        p.setContributionPoints(contribution);
        p.setLastUpdated(LocalDateTime.now());

        return repo.save(p);
    }

    public LeetCodeProfile getProfile(String username) {
        return repo.findByUsername(username)
                .orElse(null);
    }
}

