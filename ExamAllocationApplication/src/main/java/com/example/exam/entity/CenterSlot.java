package com.example.exam.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "center_slots", uniqueConstraints = @UniqueConstraint(columnNames = { "center_id", "slot_id" }))
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CenterSlot {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "center_id")
	private Center center;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "slot_id")
	private Slot slot;

	private int capacity;

	private int available;
}
