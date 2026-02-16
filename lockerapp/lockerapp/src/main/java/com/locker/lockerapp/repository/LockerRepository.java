package com.locker.lockerapp.repository;

import com.locker.lockerapp.entity.Locker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LockerRepository extends JpaRepository<Locker, Long> {
}
