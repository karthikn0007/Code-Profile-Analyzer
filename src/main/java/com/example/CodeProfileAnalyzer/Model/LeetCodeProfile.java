package com.example.CodeProfileAnalyzer.Model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;


@Entity
@Table(name = "leetcode_profile")
@Data
public class LeetCodeProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private Integer totalSolved;
    private Integer easySolved;
    private Integer mediumSolved;
    private Integer hardSolved;

    private Integer ranking;
    private Integer contributionPoints;

    private LocalDateTime lastUpdated;

    // getters & setters
}

