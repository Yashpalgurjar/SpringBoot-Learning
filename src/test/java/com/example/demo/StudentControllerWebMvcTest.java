package com.example.demo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.example.demo.dto.StudentRequestDTO;
import com.example.demo.dto.StudentResponseDTO;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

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
    void getStudentByIdReturnsStudentJson() throws Exception {
        when(studentService.getStudentById(7L)).thenReturn(studentResponse(7L));

        mockMvc.perform(get("/students/7")
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.city").value("Indore"));
    }

    @Test
    void createStudentReturnsCreatedResponse() throws Exception {
        when(studentService.saveStudent(any(StudentRequestDTO.class)))
                .thenReturn(studentResponse(1L));

        mockMvc.perform(validCreateRequest()
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_CREATE"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ravi"));

        verify(studentService).saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRejectsInvalidRequest() throws Exception {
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

        verify(studentService, never()).saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRequiresCreateAuthority() throws Exception {
        mockMvc.perform(validCreateRequest()
                        .with(user("tester").authorities(
                                new SimpleGrantedAuthority("STUDENT_READ"))))
                .andExpect(status().isForbidden());

        verify(studentService, never()).saveStudent(any(StudentRequestDTO.class));
    }

    @Test
    void createStudentRequiresAuthentication() throws Exception {
        mockMvc.perform(validCreateRequest())
                .andExpect(status().isUnauthorized());

        verify(studentService, never()).saveStudent(any(StudentRequestDTO.class));
    }

    private static MockHttpServletRequestBuilder validCreateRequest() {
        return post("/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name": "Ravi",
                          "age": 25,
                          "city": "Indore",
                          "email": "ravi@example.com",
                          "phone": 9876543210
                        }
                        """);
    }

    private static StudentResponseDTO studentResponse(Long id) {
        StudentResponseDTO response = new StudentResponseDTO();
        response.setId(id);
        response.setName("Ravi");
        response.setAge(25);
        response.setCity("Indore");
        response.setEmail("ravi@example.com");
        response.setPhone(9876543210L);
        response.setCourses(List.of());
        return response;
    }
}
