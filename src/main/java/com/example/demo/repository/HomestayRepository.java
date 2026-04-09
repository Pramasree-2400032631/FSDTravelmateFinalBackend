package com.example.demo.repository;

import com.example.demo.entity.Homestay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HomestayRepository extends JpaRepository<Homestay, String> {
    List<Homestay> findByHostId(String hostId);
}
