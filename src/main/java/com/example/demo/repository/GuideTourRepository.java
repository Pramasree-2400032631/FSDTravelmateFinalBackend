package com.example.demo.repository;

import com.example.demo.entity.GuideTour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GuideTourRepository extends JpaRepository<GuideTour, Long> {
    List<GuideTour> findByGuideEmail(String guideEmail);
}
