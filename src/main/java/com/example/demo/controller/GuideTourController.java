package com.example.demo.controller;

import com.example.demo.entity.GuideTour;
import com.example.demo.repository.GuideTourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guide-tours")
public class GuideTourController {

    @Autowired
    private GuideTourRepository guideTourRepository;

    @GetMapping
    public ResponseEntity<List<GuideTour>> getAllTours() {
        return ResponseEntity.ok(guideTourRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<GuideTour> createTour(@RequestBody GuideTour guideTour) {
        // Safe explicit save
        GuideTour saved = guideTourRepository.save(guideTour);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTour(@PathVariable Long id) {
        guideTourRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
