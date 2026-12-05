package com.example.demo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.example.demo.dto.StudentRequestDTO;
import com.example.demo.dto.StudentResponseDTO;

@WebMvcTest(StudentController.class)
@Import({
        SecurityConfig.class,
        CustomAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class
})
@ImportAutoConfiguration({
        SecurityAutoConfiguration.class,
        ServletWebSecurityAutoConfiguration.class
})
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getStudentsByCityReturnsStudentJson() throws Exception {
        StudentData student = new StudentData();
        student.setId(3L);
        student.setName("Ravi");
        student.setAge(25);
        student.setCity("Indore");
        student.setEmail("ravi@example.com");

        when(studentService.getStudentsByCity("Indore"))
                .thenReturn(List.of(student));

        mockMvc.perform(get("/students/city/Indore")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ravi"))
                .andExpect(jsonPath("$[0].city").value("Indore"));
    }

    @Test
    void createStudentReturnsCreatedResponse() throws Exception {
        when(studentService.saveStudent(any(StudentRequestDTO.class)))
                .thenReturn(studentResponse());

        mockMvc.perform(MockMvcRequestBuilders.post("/students")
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
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Ravi"));

        verify(studentService).saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRejectsInvalidRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/students")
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

        verify(studentService, never())
                .saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRejectsUserWithoutCreateAuthority() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/students")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validStudentJson()))
                .andExpect(status().isForbidden());

        verify(studentService, never())
                .saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRequiresAuthentication() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validStudentJson()))
                .andExpect(status().isUnauthorized());

        verify(studentService, never())
                .saveStudent(any(StudentRequestDTO.class));
    }

    private static String validStudentJson() {
        return """
                {
                  "name": "Ravi",
                  "age": 25,
                  "city": "Indore",
                  "email": "ravi@example.com"
                }
                """;
    }

    private static StudentResponseDTO studentResponse() {
        StudentResponseDTO response = new StudentResponseDTO();
        response.setId(10L);
        response.setName("Ravi");
        response.setAge(25);
        response.setCity("Indore");
        response.setEmail("ravi@example.com");
        response.setCourses(List.of());
        return response;
    }@Test
    void updateStudentReturnsUpdatedStudentJson() throws Exception {
        StudentResponseDTO updatedStudent = new StudentResponseDTO();
        updatedStudent.setId(7L);
        updatedStudent.setName("Ravi");
        updatedStudent.setAge(26);
        updatedStudent.setCity("Pune");
        updatedStudent.setEmail("ravi@example.com");

        when(studentService.updateStudent(eq(7L), any(StudentRequestDTO.class)))
                .thenReturn(updatedStudent);

        mockMvc.perform(MockMvcRequestBuilders.put("/students/7")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_UPDATE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Ravi",
                              "age": 26,
                              "city": "Pune",
                              "email": "ravi@example.com"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.city").value("Pune"));
    }

}