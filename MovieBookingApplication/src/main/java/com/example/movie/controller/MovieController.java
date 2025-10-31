package com.example.movie.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.movie.entity.AppUser;
import com.example.movie.entity.Booking;
import com.example.movie.entity.Movie;
import com.example.movie.entity.Show;
import com.example.movie.repository.AppUserRepository;
import com.example.movie.repository.BookingRepository;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.ShowRepository;
import com.example.movie.service.BookingService;
@RestController
@RequestMapping("/api")
public class MovieController {

	private final MovieRepository movieRepository;
	private final ShowRepository showRepository;
	private final AppUserRepository userRepository;
	private final BookingService bookingService;
	private final BookingRepository bookingRepository;


	public MovieController(MovieRepository movieRepository, ShowRepository showRepository, AppUserRepository userRepository, BookingService bookingService, BookingRepository bookingRepository) {
	this.movieRepository = movieRepository;
	this.showRepository = showRepository;
	this.userRepository = userRepository;
	this.bookingService = bookingService;
	this.bookingRepository = bookingRepository;
	}
	
	// User registration (simple)
	@PostMapping("/register")
	public ResponseEntity<AppUser> register(@RequestBody AppUser u) {
	u.setRole("CUSTOMER");
	return ResponseEntity.ok(userRepository.save(u));
	}


	// Admin: create movie
	@PostMapping("/movies")
	public ResponseEntity<Movie> addMovie(@RequestBody Movie m) { return ResponseEntity.ok(movieRepository.save(m)); }


	@PostMapping("/shows")
	public ResponseEntity<Show> addShow(@RequestBody Show s) { return ResponseEntity.ok(showRepository.save(s)); }


	// Customer: search shows
	@GetMapping("/shows")
	public ResponseEntity<List<Show>> listShows() { return ResponseEntity.ok(showRepository.findAll()); }


	// Booking
	@PostMapping("/book")
	public ResponseEntity<Booking> book(@RequestParam Long userId, @RequestParam Long showId, @RequestBody List<Long> seatIds, @RequestParam(required = false) String promo) {
	Booking b = bookingService.bookSeats(userId, showId, seatIds, promo);
	return ResponseEntity.ok(b);
	}


	@GetMapping("/bookings/{userId}")
	public ResponseEntity<List<Booking>> myBookings(@PathVariable Long userId) { return ResponseEntity.ok(bookingRepository.findByUserId(userId)); }
}
