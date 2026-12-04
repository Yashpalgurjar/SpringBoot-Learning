package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class RepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByCityReturnsStudentsInThatCity() {
        studentRepository.saveAll(List.of(
                student("Asha", 20, "Indore"),
                student("Ravi", 25, "Indore"),
                student("Maya", 22, "Pune")));

        List<String> names = studentRepository.findByCity("Indore")
                .stream()
                .map(StudentData::getName)
                .toList();

        assertEquals(2, names.size());
        assertEquals(List.of("Asha", "Ravi"), names.stream().sorted().toList());
    }

    @Test
    void findStudentsByAgeJPQLReturnsStudentsOlderThanThreshold() {
        studentRepository.saveAll(List.of(
                student("Asha", 20, "Indore"),
                student("Ravi", 25, "Pune")));

        List<String> names = studentRepository.findStudentsByAgeJPQL(20)
                .stream()
                .map(StudentData::getName)
                .toList();

        assertEquals(List.of("Ravi"), names);
    }

    private static StudentData student(String name, int age, String city) {
        StudentData student = new StudentData();
        student.setName(name);
        student.setAge(age);
        student.setCity(city);
        student.setEmail(name.toLowerCase() + "@example.com");
        return student;
    }
}
