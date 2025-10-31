package com.example.exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.exam.entity.CenterSlot;

import jakarta.persistence.LockModeType;

public interface CenterSlotRepository extends JpaRepository<CenterSlot, Long> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select cs from CenterSlot cs where cs.center.id = :centerId and cs.slot.id = :slotId")
	CenterSlot findForUpdate(@Param("centerId") Long centerId, @Param("slotId") Long slotId);

	List<CenterSlot> findBySlotId(Long slotId);

}