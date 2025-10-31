package com.example.movie.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AppUser {
	
	@Id
	@GeneratedValue
	private Long id;
	
	private String username;
	
	private String password;
	
	private String role;
	
	private BigDecimal totalSpent = BigDecimal.ZERO;
	
	private int totalBookings = 0;
}
