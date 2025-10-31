package com.example.exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.exam.entity.Allocation;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {
	
	List<Allocation> findByCandidatePost_Candidate_RegistrationNumber(String reg);

}
