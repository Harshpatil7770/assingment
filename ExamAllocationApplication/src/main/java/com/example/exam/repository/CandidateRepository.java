package com.example.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.exam.entity.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, String>{

}
