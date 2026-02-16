package com.locker.lockerapp.service;

import com.locker.lockerapp.entity.Booking;
import com.locker.lockerapp.entity.Locker;
import com.locker.lockerapp.entity.User;
import com.locker.lockerapp.enums.LockerStatus;
import com.locker.lockerapp.exception.BusinessException;
import com.locker.lockerapp.repository.BookingRepository;
import com.locker.lockerapp.repository.LockerRepository;
import com.locker.lockerapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;



@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final LockerRepository lockerRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public BookingService(BookingRepository bookingRepository,
                          LockerRepository lockerRepository,
                          UserRepository userRepository,
                          EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.lockerRepository = lockerRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Transactional
    public Booking createBooking(Booking booking) {

        if (booking.getLockers().size() > 3) {
            throw new BusinessException("Maksimal 3 locker!");
        }

        User user = userRepository.findById(booking.getUser().getId())
                .orElseThrow(() -> new BusinessException("User tidak ditemukan"));

        List<Locker> lockers = booking.getLockers().stream()
                .map(l -> {
                    Locker locker = lockerRepository.findById(l.getId())
                            .orElseThrow(() -> new BusinessException("Locker tidak ditemukan"));

                    if (locker.getStatus() != LockerStatus.AVAILABLE) {
                        throw new BusinessException("Locker tidak tersedia");
                    }

                    locker.setStatus(LockerStatus.BOOKED);
                    return locker;
                })
                .toList();

        long days = ChronoUnit.DAYS.between(
                booking.getStartDate(),
                booking.getEndDate()
        );

        if (days <= 0) days = 1;

        BigDecimal deposit = BigDecimal.valueOf(10000)
                .multiply(BigDecimal.valueOf(lockers.size()))
                .multiply(BigDecimal.valueOf(days));

        booking.setUser(user);
        booking.setLockers(lockers);
        booking.setDeposit(deposit);

        String generatedPassword = String.valueOf(
                (int)(Math.random() * 9000) + 1000
        );

        booking.setLockerPassword(generatedPassword);

        String lockerNumbers = lockers.stream()
                .map(Locker::getLockerNumber)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");

        emailService.sendEmail(
                user.getEmail(),
                lockerNumbers,
                booking.getLockerPassword()
        );

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking finishBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking tidak ditemukan"));

        if (booking.isFinished()) {
            throw new RuntimeException("Booking sudah selesai");
        }

        LocalDate today = LocalDate.now();

        long lateDays = ChronoUnit.DAYS.between(
                booking.getEndDate(),
                today
        );

        if (lateDays < 0) {
            lateDays = 0;
        }

        BigDecimal penalty = BigDecimal.valueOf(5000)
                .multiply(BigDecimal.valueOf(lateDays));

        booking.setPenalty(penalty);

        BigDecimal remaining = booking.getDeposit().subtract(penalty);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            // Deposit tidak cukup
            booking.setRemainingDeposit(BigDecimal.ZERO);
        } else {
            booking.setRemainingDeposit(remaining);
        }

        // 🔥 Kembalikan locker ke AVAILABLE
        booking.getLockers().forEach(locker ->
                locker.setStatus(LockerStatus.AVAILABLE)
        );

        booking.setFinished(true);

        return booking;
    }

    @Transactional(noRollbackFor = RuntimeException.class)
    public String openLocker(Long bookingId, String inputPassword) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking tidak ditemukan"));

        if (booking.isFinished()) {
            throw new RuntimeException("Booking sudah selesai");
        }

        if (booking.getPasswordUsageCount() >= 2) {
            throw new RuntimeException("Password sudah tidak bisa digunakan");
        }


        if (!booking.getLockerPassword().equals(inputPassword)) {

            booking.setWrongPasswordCount(
                    booking.getWrongPasswordCount() + 1
            );


            if (booking.getWrongPasswordCount() >= 3) {

                // Locker jadi LOCKED
                booking.getLockers().forEach(locker ->
                        locker.setStatus(LockerStatus.LOCKED)
                );

                // Booking hangus
                booking.setFinished(true);

                // Deposit hangus
                booking.setRemainingDeposit(BigDecimal.ZERO);

                throw new RuntimeException(
                        "Locker terkunci! Deposit hangus. Bayar 25.000 untuk pembebasan."
                );
            }


            throw new RuntimeException("Password salah");
        }


        booking.setPasswordUsageCount(
                booking.getPasswordUsageCount() + 1
        );

        return "Locker berhasil dibuka";
    }


}
