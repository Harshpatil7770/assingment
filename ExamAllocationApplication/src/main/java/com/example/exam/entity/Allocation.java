package com.example.exam.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "allocations")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Allocation {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne
	@JoinColumn(name = "candidate_post_id")
	private CandidatePost candidatePost;

	@ManyToOne
	@JoinColumn(name = "center_id")
	private Center center;

	@ManyToOne
	@JoinColumn(name = "slot_id")
	private Slot slot;

	private String status;

}