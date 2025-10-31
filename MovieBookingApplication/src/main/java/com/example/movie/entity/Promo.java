package com.example.movie.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Promo {
	
	@Id
	@GeneratedValue
	private Long id;
	
	private String code;
	
	private String type; 
	
	private LocalDateTime expiry;
	
	private boolean active = true;
}
