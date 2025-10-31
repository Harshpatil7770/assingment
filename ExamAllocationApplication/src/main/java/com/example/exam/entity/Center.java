package com.example.exam.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Entity
@Table(name = "centers")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Center {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;
	
	private boolean isPwdFriendly;

	@OneToMany(mappedBy = "center", cascade = CascadeType.ALL)
	private List<CenterSlot> centerSlots;
}
