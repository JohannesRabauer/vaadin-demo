package com.example.carconfigurator.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.carconfigurator.entity.ColorOption;

public interface ColorOptionRepository extends JpaRepository<ColorOption, Long> {
}
