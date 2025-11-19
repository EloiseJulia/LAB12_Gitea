package com.example.student_api.repository;

import com.example.student_api.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Spring Data JPA automatically provides:
    // - save(Student student)
    // - findById(Long id)
    // - findAll()
    // - deleteById(Long id)
    // - count()
    // - existsById(Long id)

    // Custom query methods:
    Optional<Student> findByEmail(String email);

    List<Student> findByName(String name);

    List<Student> findByAgeGreaterThan(Integer age);

    List<Student> findByAgeBetween(Integer minAge, Integer maxAge);
}