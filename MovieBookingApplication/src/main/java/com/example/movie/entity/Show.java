package com.example.movie.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Show {

	@Id @GeneratedValue
	private Long id;
	
	@ManyToOne
	private Movie movie;
	
	private LocalDateTime startTime;
	
	private int totalSeats;
	
	private BigDecimal pricePerSeat;
}
