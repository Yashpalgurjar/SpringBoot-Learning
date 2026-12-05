package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    @BeforeEach
    void clearDatabase() {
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
    void deleteStudentRemovesRecordFromDatabase() throws Exception {

        StudentData savedStudent = studentRepository.save(
                student("Asha", 22, "Pune", "asha@example.com")
        );

        mockMvc.perform(delete("/students/{id}", savedStudent.getId())
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_DELETE")))
                        .with(csrf()))

                .andExpect(status().isOk())
                .andExpect(content().string("Student Deleted"));

        assertFalse(
                studentRepository.findById(savedStudent.getId()).isPresent()
        );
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