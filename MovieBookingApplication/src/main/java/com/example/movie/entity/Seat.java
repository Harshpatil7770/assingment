package com.example.movie.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Seat {

	@Id @GeneratedValue
	private Long id;
	
	@ManyToOne
	private Show show;
	
	private String seatNumber;
	
	private boolean booked = false;

	@Version
	private Long version;
}
