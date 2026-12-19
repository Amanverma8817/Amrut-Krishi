package com.example.demowq.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demowq.model.Machinery;

public interface MachineryRepository extends JpaRepository<Machinery, Long> {

    List<Machinery> findByCategory(String category);

    List<Machinery> findByCategoryNot(String category);

    List<Machinery> findBySoldFalse();

    List<Machinery> findByCategoryAndSoldFalse(String category);
}