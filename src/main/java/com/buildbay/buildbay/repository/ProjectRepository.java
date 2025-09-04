package com.buildbay.buildbay.repository;

import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.model.User;

import jakarta.transaction.Transactional;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;


public interface ProjectRepository extends JpaRepository<Project, Long> {
    boolean existsByIdAndUser_Id(Long id, Long userId);

    @Modifying
    @Transactional
    void deleteByIdAndUser_Id(Long id, Long userId);

    List<Project> findByUser(User user);

    // ProjectRepository.java
    Page<Project> findByNameContainingIgnoreCase(String name, Pageable pageable);

}