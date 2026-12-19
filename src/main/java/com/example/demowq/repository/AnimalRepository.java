package com.example.demowq.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demowq.model.Animal;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    List<Animal> findByCategory(String category);

    List<Animal> findBySoldFalse();

    List<Animal> findByCategoryAndSoldFalse(String category);
}