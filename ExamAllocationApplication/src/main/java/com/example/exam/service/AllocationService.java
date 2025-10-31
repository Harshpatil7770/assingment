package com.example.exam.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.exam.entity.Allocation;
import com.example.exam.entity.Candidate;
import com.example.exam.entity.CandidatePost;
import com.example.exam.entity.Center;
import com.example.exam.entity.CenterSlot;
import com.example.exam.entity.Slot;
import com.example.exam.repository.AllocationRepository;
import com.example.exam.repository.CandidateRepository;
import com.example.exam.repository.CenterRepository;
import com.example.exam.repository.CenterSlotRepository;
import com.example.exam.repository.SlotRepository;

@Service
public class AllocationService {

	private final CandidateRepository candidateRepository;
	private final CenterRepository centerRepository;
	private final SlotRepository slotRepository;
	private final CenterSlotRepository centerSlotRepository;
	private final AllocationRepository allocationRepository;

	public AllocationService(CandidateRepository candidateRepository, CenterRepository centerRepository,
			SlotRepository slotRepository, CenterSlotRepository centerSlotRepository,
			AllocationRepository allocationRepository) {
		this.candidateRepository = candidateRepository;
		this.centerRepository = centerRepository;
		this.slotRepository = slotRepository;
		this.centerSlotRepository = centerSlotRepository;
		this.allocationRepository = allocationRepository;
	}

	@Transactional
	public void allocateAll() {
		// naive but functional approach: iterate candidates and try allocate
		List<Candidate> candidates = candidateRepository.findAll();
		List<Slot> allSlots = slotRepository.findAll();

		// map slot times so we can enforce female constraint on last slot
		String lastSlotTime = allSlots.stream().map(Slot::getSlotTime).sorted().reduce((first, second) -> second)
				.orElse(null);

		for (Candidate c : candidates) {
			List<CandidatePost> posts = c.getPosts();
			if (posts == null || posts.isEmpty())
				continue;

			// if candidate has multiple posts
			if (posts.size() > 1) {
				// try to find a center and a set of distinct slots on same date satisfying
				// constraints
				boolean allocatedGroup = tryAllocateMultiplePosts(c, posts, allSlots, lastSlotTime);
				if (!allocatedGroup) {
					// mark all posts pending
					posts.forEach(p -> markPending(p));
				}
			} else {
				CandidatePost post = posts.get(0);
				boolean ok = tryAllocateSingle(c, post, allSlots, lastSlotTime);
				if (!ok)
					markPending(post);
			}
		}
	}
	
	private void markPending(CandidatePost p) {
		Allocation alloc = p.getAllocation();
		if (alloc == null)
			alloc = new Allocation();
		alloc.setCandidatePost(p);
		alloc.setCenter(null);
		alloc.setSlot(null);
		alloc.setStatus("PENDING");
		p.setAllocation(alloc);
		allocationRepository.save(alloc);
	}
	
	private boolean tryAllocateSingle(Candidate c, CandidatePost post, List<Slot> allSlots, String lastSlotTime) {
		// choose slot list filtered by gender and candidate pwd
		List<Slot> validSlots = allSlots.stream()
				.filter(s -> !("F".equalsIgnoreCase(c.getGender()) && s.getSlotTime().equals(lastSlotTime)))
				.collect(Collectors.toList());

		List<Center> centers = centerRepository.findAll();
		// for PWD constraint, filter centers
		if (c.isPwd())
			centers = centers.stream().filter(Center::isPwdFriendly).collect(Collectors.toList());

		for (Center center : centers) {
			for (Slot slot : validSlots) {
				// lock centerSlot
				CenterSlot cs = centerSlotRepository.findForUpdate(center.getId(), slot.getId());
				if (cs != null && cs.getAvailable() > 0) {
					cs.setAvailable(cs.getAvailable() - 1);
					centerSlotRepository.save(cs);

					Allocation alloc = new Allocation();
					alloc.setCandidatePost(post);
					alloc.setCenter(center);
					alloc.setSlot(slot);
					alloc.setStatus("ALLOCATED");
					post.setAllocation(alloc);
					allocationRepository.save(alloc);
					return true;
				}
			}
		}
		return false;
	}
	
	private boolean tryAllocateMultiplePosts(Candidate c, List<CandidatePost> posts, List<Slot> slots,
			String lastSlotTime) {
		// need distinct slots on same date and same center
		List<Slot> validSlots = slots.stream()
				.filter(s -> !("F".equalsIgnoreCase(c.getGender()) && s.getSlotTime().equals(lastSlotTime)))
				.collect(Collectors.toList());

		List<Center> centers = centerRepository.findAll();
		if (c.isPwd())
			centers = centers.stream().filter(Center::isPwdFriendly).collect(Collectors.toList());

		int needed = posts.size();

		for (Center center : centers) {
			// try to find 'needed' distinct slots with available capacity
			List<Slot> chosen = new ArrayList<>();
			List<CenterSlot> locked = new ArrayList<>();
			boolean success = true;
			for (Slot s : validSlots) {
				if (chosen.size() == needed)
					break;
				CenterSlot cs = centerSlotRepository.findForUpdate(center.getId(), s.getId());
				if (cs != null && cs.getAvailable() > 0) {
					chosen.add(s);
					locked.add(cs);
				}
			}
			if (chosen.size() == needed) {
				// allocate: decrement available and create allocations
				for (int i = 0; i < needed; i++) {
					CenterSlot cs = locked.get(i);
					cs.setAvailable(cs.getAvailable() - 1);
					centerSlotRepository.save(cs);

					CandidatePost post = posts.get(i);
					Allocation alloc = new Allocation();
					alloc.setCandidatePost(post);
					alloc.setCenter(center);
					alloc.setSlot(chosen.get(i));
					alloc.setStatus("ALLOCATED");
					post.setAllocation(alloc);
					allocationRepository.save(alloc);
				}
				return true;
			}
			// otherwise continue to next center
		}
		return false;
	}
	
	public List<Allocation> getAllocationsForRegistration(String reg) {
		return allocationRepository.findByCandidatePost_Candidate_RegistrationNumber(reg);
	}
}