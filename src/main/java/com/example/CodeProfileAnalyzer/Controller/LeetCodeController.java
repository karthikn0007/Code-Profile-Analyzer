package com.example.CodeProfileAnalyzer.Controller;

import com.example.CodeProfileAnalyzer.Model.LeetCodeProfile;
import com.example.CodeProfileAnalyzer.Service.LeetCodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leetcode")
public class LeetCodeController {

    private final LeetCodeService service;

    public LeetCodeController(LeetCodeService service) {
        this.service = service;
    }

    // scrape + save + return data
    @PostMapping("/fetch/{username}")
    public ResponseEntity<LeetCodeProfile> fetch(@PathVariable String username) {
        return ResponseEntity.ok(service.fetchAndSave(username));
    }

    // fetch from DB only
    @GetMapping("/{username}")
    public ResponseEntity<?> view(@PathVariable String username) {
        var profile = service.getProfile(username);
        return profile == null
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(profile);
    }
}

