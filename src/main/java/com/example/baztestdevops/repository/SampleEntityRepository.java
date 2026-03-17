package com.example.baztestdevops.repository;

import com.example.baztestdevops.entity.SampleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SampleEntityRepository extends JpaRepository<SampleEntity, Long> {

    List<SampleEntity> findByNameContainingIgnoreCase(String name);
}
