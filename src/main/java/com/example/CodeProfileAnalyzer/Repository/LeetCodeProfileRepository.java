package com.example.CodeProfileAnalyzer.Repository;

import com.example.CodeProfileAnalyzer.Model.LeetCodeProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeetCodeProfileRepository
        extends JpaRepository<LeetCodeProfile, Long> {

    Optional<LeetCodeProfile> findByUsername(String username);
    List<LeetCodeProfile> findAllByOrderByIdDesc();

}

