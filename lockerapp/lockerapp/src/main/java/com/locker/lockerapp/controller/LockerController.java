package com.locker.lockerapp.controller;

import com.locker.lockerapp.entity.Locker;
import com.locker.lockerapp.service.LockerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lockers")
public class LockerController {

    private final LockerService lockerService;

    public LockerController(LockerService lockerService) {
        this.lockerService = lockerService;
    }

    @PostMapping
    public Locker createLocker(@RequestBody Locker locker) {
        return lockerService.saveLocker(locker);
    }

    @GetMapping
    public List<Locker> getAllLockers() {
        return lockerService.getAllLockers();
    }
}
