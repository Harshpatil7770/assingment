package com.example.exam.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.exam.entity.Allocation;
import com.example.exam.service.AllocationService;

@RestController
@RequestMapping("/api")
public class AllocationController {

	private final AllocationService allocationService;
	public AllocationController(AllocationService allocationService) { this.allocationService = allocationService; }


	@PostMapping("/allocate")
	public ResponseEntity<String> allocate() {
	allocationService.allocateAll();
	return ResponseEntity.ok("Allocation run completed");
	}


	@GetMapping("/allocation/{registrationNumber}")
	public ResponseEntity<List<Allocation>> getAllocations(@PathVariable String registrationNumber) {
	List<Allocation> allocs = allocationService.getAllocationsForRegistration(registrationNumber);
	return ResponseEntity.ok(allocs);
	}
}
