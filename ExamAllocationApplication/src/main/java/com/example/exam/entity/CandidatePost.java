package com.example.exam.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "candidate_posts")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CandidatePost {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String postName;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "candidate_reg")
	private Candidate candidate;

	@OneToOne(mappedBy = "candidatePost", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private Allocation allocation;

}