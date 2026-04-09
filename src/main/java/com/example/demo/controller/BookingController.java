package com.example.demo.controller;

import com.example.demo.dto.BookingDto;
import com.example.demo.entity.Booking;
import com.example.demo.entity.User;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingDto dto, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Booking booking = new Booking();
        booking.setTouristId(userDetails.getId());
        booking.setTouristName(dto.getTouristName());
        booking.setTouristPhone(dto.getTouristPhone());
        booking.setTouristEmail(dto.getTouristEmail());

        booking.setHomestayId(dto.getHomestayId());
        booking.setGuideId(dto.getGuideId());
        booking.setPlaceId(dto.getPlaceId());
        booking.setPlaceName(dto.getPlaceName());
        booking.setBookingType(dto.getBookingType());

        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setVisitDate(dto.getVisitDate());

        booking.setNumberOfPeople(dto.getNumberOfPeople());
        booking.setTotalAmount(dto.getTotalAmount());
        booking.setNotes(dto.getNotes());
        
        // Save first so it gets a database ID.
        booking = bookingRepository.save(booking);
        
        // Then generate fake friendly "BK00{id}" if needed, and save again.
        booking.setBookingId("BK" + String.format("%03d", booking.getId()));
        bookingRepository.save(booking);

        return ResponseEntity.ok(booking);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<Booking> bookings = bookingRepository.findByTouristId(userDetails.getId());
        return ResponseEntity.ok(bookings);
    }
}
