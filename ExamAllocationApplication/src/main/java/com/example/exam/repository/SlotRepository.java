package com.example.exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.exam.entity.Slot;

public interface SlotRepository extends JpaRepository<Slot, Long> {

}
