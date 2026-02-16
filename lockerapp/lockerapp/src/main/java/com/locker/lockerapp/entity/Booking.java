package com.locker.lockerapp.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relasi ke User
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Relasi ke Locker
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "booking_lockers",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "locker_id")
    )
    private List<Locker> lockers;

    private LocalDate startDate;
    private LocalDate endDate;

    private BigDecimal deposit;
    private boolean finished = false;

    private BigDecimal penalty = BigDecimal.ZERO;

    private BigDecimal remainingDeposit = BigDecimal.ZERO;

    private String lockerPassword;

    private int passwordUsageCount = 0;

    private int wrongPasswordCount = 0;

    public int getWrongPasswordCount() {
        return wrongPasswordCount;
    }

    public void setWrongPasswordCount(int wrongPasswordCount) {
        this.wrongPasswordCount = wrongPasswordCount;
    }

    public int getPasswordUsageCount() {
        return passwordUsageCount;
    }

    public void setPasswordUsageCount(int passwordUsageCount) {
        this.passwordUsageCount = passwordUsageCount;
    }

    public String getLockerPassword() {
        return lockerPassword;
    }

    public void setLockerPassword(String lockerPassword) {
        this.lockerPassword = lockerPassword;
    }

    public boolean isFinished() {
        return finished;
    }

    public BigDecimal getRemainingDeposit() {
        return remainingDeposit;
    }

    public void setRemainingDeposit(BigDecimal remainingDeposit) {
        this.remainingDeposit = remainingDeposit;
    }

    public BigDecimal getPenalty() {
        return penalty;
    }

    public void setPenalty(BigDecimal penalty) {
        this.penalty = penalty;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Locker> getLockers() {
        return lockers;
    }

    public void setLockers(List<Locker> lockers) {
        this.lockers = lockers;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }
}
