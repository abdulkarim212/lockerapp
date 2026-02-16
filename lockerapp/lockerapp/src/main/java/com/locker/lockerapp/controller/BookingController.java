package com.locker.lockerapp.controller;

import com.locker.lockerapp.entity.Booking;
import com.locker.lockerapp.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    @PutMapping("/{id}/finish")
    public Booking finishBooking(@PathVariable Long id) {
        return bookingService.finishBooking(id);
    }

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Booking createBooking(@Valid @RequestBody Booking booking) {
        return bookingService.createBooking(booking);
    }

    @PostMapping("/{id}/open")
    public String openLocker(@PathVariable Long id,
                             @RequestParam String password) {
        return bookingService.openLocker(id, password);
    }

}
