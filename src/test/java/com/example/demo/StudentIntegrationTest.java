package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void clearDatabase() {
        courseRepository.deleteAll();
        studentRepository.deleteAll();
    }

    @Test
    void createStudentPersistsItInDatabase() throws Exception {
        mockMvc.perform(post("/students")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_CREATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ravi",
                                  "age": 25,
                                  "city": "Indore",
                                  "email": "ravi@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ravi"));

        assertEquals(1L, studentRepository.count());
        assertEquals("ravi@example.com",
                studentRepository.findAll().get(0).getEmail());
    }

    @Test
    void getStudentByIdReturnsStudentFromDatabase() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(get("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedStudent.getId()))
                .andExpect(jsonPath("$.name").value("Asha"))
                .andExpect(jsonPath("$.city").value("Pune"));
    }

    @Test
    void getStudentsReturnsPageOfPersistedStudents() throws Exception {
        studentRepository.save(student("Asha", 22, "Pune", "asha@example.com"));
        studentRepository.save(student("Ravi", 25, "Indore", "ravi@example.com"));

        mockMvc.perform(get("/students?page=0&size=10")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void repositoryFindByCityReturnsMatchingStudents() {
        studentRepository.saveAll(List.of(
                student("Asha", 20, "Indore", "asha@example.com"),
                student("Ravi", 25, "Indore", "ravi@example.com"),
                student("Maya", 22, "Pune", "maya@example.com")));

        List<String> names = studentRepository.findByCity("Indore")
                .stream()
                .map(StudentData::getName)
                .sorted()
                .toList();

        assertEquals(List.of("Asha", "Ravi"), names);
    }

    @Test
    void repositoryJpqlAgeQueryReturnsOnlyStudentsAboveThreshold() {
        studentRepository.saveAll(List.of(
                student("Asha", 20, "Indore", "asha@example.com"),
                student("Ravi", 25, "Pune", "ravi@example.com")));

        List<String> names = studentRepository.findStudentsByAgeJPQL(20)
                .stream()
                .map(StudentData::getName)
                .toList();

        assertEquals(List.of("Ravi"), names);
    }

    @Test
    void getStudentsByCityReturnsOnlyMatchingStudents() throws Exception {
        studentRepository.save(student("Asha", 22, "Pune", "asha@example.com"));
        studentRepository.save(student("Ravi", 25, "Indore", "ravi@example.com"));

        mockMvc.perform(get("/students/city/{city}", "Indore")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ravi"))
                .andExpect(jsonPath("$[0].city").value("Indore"));
    }

    @Test
    void createCourseForStudentPersistsStudentRelationship() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(post("/courses")
                        .with(user("tester"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseName": "Spring Boot",
                                  "student": {
                                    "id": %d,
                                    "name": "Asha",
                                    "age": 22,
                                    "city": "Pune",
                                    "email": "asha@example.com"
                                  }
                                }
                                """.formatted(savedStudent.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Spring Boot"))
                .andExpect(jsonPath("$.student.id").value(savedStudent.getId()));

        Course savedCourse = courseRepository.findAll().get(0);
        assertEquals(savedStudent.getId(), savedCourse.getStudent().getId());
    }

    @Test
    void updateStudentChangesDatabaseRecord() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(put("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_UPDATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha",
                                  "age": 22,
                                  "city": "Indore",
                                  "email": "asha@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Indore"));

        StudentData updatedStudent = studentRepository.findById(savedStudent.getId())
                .orElseThrow();
        assertEquals("Indore", updatedStudent.getCity());
    }

    @Test
    void updateMissingStudentReturnsNotFound() throws Exception {
        mockMvc.perform(put("/students/{id}", 999999L)
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_UPDATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha",
                                  "age": 22,
                                  "city": "Indore",
                                  "email": "asha@example.com"
                                }
                                """))
                .andExpect(status().isNotFound());

        assertEquals(0L, studentRepository.count());
    }

    @Test
    void createStudentWithInvalidDataReturnsBadRequestWithoutPersisting() throws Exception {
        mockMvc.perform(post("/students")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_CREATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "age": 17,
                                  "city": "",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0L, studentRepository.count());
    }

    @Test
    void getStudentsWithoutAuthenticationReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getStudentsWithoutReadAuthorityIsForbidden() throws Exception {
        mockMvc.perform(get("/students")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_CREATE"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void createStudentWithoutCreateAuthorityIsForbidden() throws Exception {
        mockMvc.perform(post("/students")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ravi",
                                  "age": 25,
                                  "city": "Indore",
                                  "email": "ravi@example.com"
                                }
                                """))
                .andExpect(status().isForbidden());

        assertEquals(0L, studentRepository.count());
    }

    @Test
    void updateStudentWithoutUpdateAuthorityIsForbidden() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(put("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha",
                                  "age": 22,
                                  "city": "Indore",
                                  "email": "asha@example.com"
                                }
                                """))
                .andExpect(status().isForbidden());

        assertEquals("Pune", studentRepository.findById(savedStudent.getId())
                .orElseThrow()
                .getCity());
    }

    @Test
    void deleteStudentWithoutDeleteAuthorityIsForbidden() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(delete("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_UPDATE"))))
                .andExpect(status().isForbidden());

        assertTrue(studentRepository.existsById(savedStudent.getId()));
    }

    @Test
    void deleteStudentRemovesRecordFromDatabase() throws Exception {
        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com"));

        mockMvc.perform(delete("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_DELETE"))))
                .andExpect(status().isOk())
                .andExpect(content().string("Student Deleted"));

        assertFalse(studentRepository.existsById(savedStudent.getId()));
    }

    @Test
    void deleteMissingStudentReturnsNotFound() throws Exception {
        mockMvc.perform(delete("/students/{id}", 999999L)
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_DELETE"))))
                .andExpect(status().isNotFound());

        assertEquals(0L, studentRepository.count());
    }

    @Test
    void getMissingStudentReturnsNotFound() throws Exception {
        mockMvc.perform(get("/students/{id}", 999999L)
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isNotFound());
    }

    private static StudentData student(
            String name, int age, String city, String email) {
        StudentData student = new StudentData();
        student.setName(name);
        student.setAge(age);
        student.setCity(city);
        student.setEmail(email);
        return student;
    }
}