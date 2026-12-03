package com.freshstart.repository;

import com.freshstart.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByMatricNumberIgnoreCase(String matricNumber);
}
