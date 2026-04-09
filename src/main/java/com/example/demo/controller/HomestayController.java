package com.example.demo.controller;

import com.example.demo.entity.Homestay;
import com.example.demo.repository.HomestayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/homestays")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class HomestayController {

    @Autowired
    private HomestayRepository homestayRepository;

    // PUBLIC Endpoint: Everyone can view homestays
    @GetMapping
    public List<Homestay> getAllHomestays() {
        return homestayRepository.findAll();
    }

    // PUBLIC Endpoint: View specific homestay
    @GetMapping("/{id}")
    public ResponseEntity<Homestay> getHomestayById(@PathVariable String id) {
        Optional<Homestay> homestay = homestayRepository.findById(id);
        return homestay.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PROTECTED: Only authenticated users (Hosts/Admins) can add homestays
    @PostMapping
    public ResponseEntity<?> addHomestay(@RequestBody Homestay homestay, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        Homestay saved = homestayRepository.save(homestay);
        return ResponseEntity.ok(saved);
    }

    // PROTECTED: Update homestay
    @PutMapping("/{id}")
    public ResponseEntity<?> updateHomestay(@PathVariable String id, @RequestBody Homestay updates, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        Optional<Homestay> existingOpt = homestayRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Homestay existing = existingOpt.get();
        // Manually update fields
        if(updates.getName() != null) existing.setName(updates.getName());
        if(updates.getDescription() != null) existing.setDescription(updates.getDescription());
        if(updates.getPricePerNight() != null) existing.setPricePerNight(updates.getPricePerNight());
        if(updates.getIsAvailable() != null) existing.setIsAvailable(updates.getIsAvailable());
        if(updates.getPhone() != null) existing.setPhone(updates.getPhone());
        // Handle lists gracefully
        if(updates.getFacilities() != null) existing.setFacilities(updates.getFacilities());
        if(updates.getImages() != null) existing.setImages(updates.getImages());

        Homestay saved = homestayRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    // PROTECTED: Delete homestay
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteHomestay(@PathVariable String id, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        if (!homestayRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        homestayRepository.deleteById(id);
        return ResponseEntity.ok("Deleted successfully");
    }
}
