package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class RepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void findByCity_returnsStudentsFromThatCity() {
        StudentData student = new StudentData();
        student.setName("Asha");
        student.setAge(20);
        student.setCity("Indore");
        student.setEmail("asha@example.com");
        student.setPhone(9876543210L);

        studentRepository.save(student);

        var results = studentRepository.findByCity("Indore");

        assertEquals(1, results.size());
        assertEquals("Asha", results.get(0).getName());
    }
    @Test
    void findStudentsByAgeJPQL_returnsOnlyMatchingAge() {
        StudentData asha = new StudentData();
        asha.setName("Asha");
        asha.setAge(20);
        asha.setCity("Indore");
        asha.setEmail("asha@example.com");
        asha.setPhone(9876543210L);

        StudentData ravi = new StudentData();
        ravi.setName("Ravi");
        ravi.setAge(25);
        ravi.setCity("Bhopal");
        ravi.setEmail("ravi@example.com");
        ravi.setPhone(9876543211L);

        studentRepository.save(asha);
        studentRepository.save(ravi);

        var results = studentRepository.findStudentsByAgeJPQL(20);

        assertEquals(1, results.size());
        assertEquals("Ravi", results.get(0).getName());
    }
}