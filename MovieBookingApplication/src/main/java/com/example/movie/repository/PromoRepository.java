package com.example.movie.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.movie.entity.Promo;

public interface PromoRepository extends JpaRepository<Promo, Long> {
	Optional<Promo> findByCodeAndActiveTrue(String code);

}
