package com.example.demowq.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demowq.model.Crop;

public interface CropRepository extends JpaRepository<Crop, Long> {

    List<Crop> findBySeason(String season);
}