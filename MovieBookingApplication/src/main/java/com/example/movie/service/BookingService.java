package com.example.movie.service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.movie.entity.AppUser;
import com.example.movie.entity.Booking;
import com.example.movie.entity.Promo;
import com.example.movie.entity.Seat;
import com.example.movie.entity.Show;
import com.example.movie.repository.AppUserRepository;
import com.example.movie.repository.BookingRepository;
import com.example.movie.repository.PromoRepository;
import com.example.movie.repository.SeatRepository;
import com.example.movie.repository.ShowRepository;


@Service
public class BookingService {

	private final SeatRepository seatRepository;
	private final ShowRepository showRepository;
	private final BookingRepository bookingRepository;
	private final AppUserRepository userRepository;
	private final PromoRepository promoRepository;


	public BookingService(SeatRepository seatRepository, ShowRepository showRepository, BookingRepository bookingRepository, AppUserRepository userRepository, PromoRepository promoRepository) {
	this.seatRepository = seatRepository;
	this.showRepository = showRepository;
	this.bookingRepository = bookingRepository;
	this.userRepository = userRepository;
	this.promoRepository = promoRepository;
	}
	
	@Transactional
	public Booking bookSeats(Long userId, Long showId, List<Long> seatIds, String promoCode) {
		AppUser user = userRepository.findById(userId).orElseThrow();
		Show show = showRepository.findById(showId).orElseThrow();

		// Lock seats pessimistically to avoid double booking
		List<Seat> seats = seatRepository.findAllByIdForUpdate(seatIds);
		if (seats.size() != seatIds.size())
			throw new RuntimeException("Some seats not found");

		for (Seat s : seats)
			if (s.isBooked())
				throw new RuntimeException("Seat already booked: " + s.getSeatNumber());

		// calculate amount
		BigDecimal total = show.getPricePerSeat().multiply(new BigDecimal(seats.size()));

		// promo validation
		Promo promo = null;
		if (promoCode != null && !promoCode.isEmpty()) {
			promo = promoRepository.findByCodeAndActiveTrue(promoCode)
					.orElseThrow(() -> new RuntimeException("Invalid promo"));
			if (promo.getExpiry().isBefore(LocalDateTime.now()))
				throw new RuntimeException("Promo expired");

			boolean eligible = user.getTotalBookings() > 5
					|| user.getTotalSpent().compareTo(new BigDecimal("1500")) > 0;
			if (!eligible)
				throw new RuntimeException("User not eligible for promo");

			if ("FREE_SEAT".equals(promo.getType())) {
				// make one seat free: reduce total by pricePerSeat
				if (seats.size() >= 1)
					total = total.subtract(show.getPricePerSeat());
			} else if ("FLAT_250".equals(promo.getType())) {
				total = total.subtract(new BigDecimal("250"));
			}
			if (total.compareTo(BigDecimal.ZERO) < 0)
				total = BigDecimal.ZERO;
		}

		// mark seats as booked
		for (Seat s : seats) {
			s.setBooked(true);
		}
		seatRepository.saveAll(seats);

		// create booking
		Booking b = new Booking();
		b.setUser(user);
		b.setShow(show);
		b.setSeats(seats);
		b.setAmountPaid(total);
		b.setPromoCode(promoCode);
		b.setBookingTime(LocalDateTime.now());
		bookingRepository.save(b);

		// update user stats
		user.setTotalBookings(user.getTotalBookings() + 1);
		user.setTotalSpent(user.getTotalSpent().add(total));
		userRepository.save(user);

		return b;
	}
}
