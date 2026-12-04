package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.dto.StudentRequestDTO;
import com.example.demo.dto.StudentResponseDTO;
import com.example.demo.exception.StudentNotFoundException;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService unit tests (Mockito)")
class StudentServiceMockTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    @DisplayName("Mocks are created and injected")
    void shouldCreateMocksAndInjectThem() {
        assertNotNull(studentRepository);
        assertNotNull(studentService);
    }

    @Test
    @DisplayName("saveStudent saves the request and returns the saved student")
    void shouldSaveStudent() {
        var request = studentRequest("Yashu", 21, "Indore", "yashu@example.com");
        when(studentRepository.save(any(StudentData.class))).thenAnswer(invocation -> {
            StudentData student = invocation.getArgument(0);
            student.setId(1L);
            return student;
        });

        StudentResponseDTO response = studentService.saveStudent(request);

        assertEquals(1L, response.getId());
        assertEquals("Yashu", response.getName());
        assertEquals(21, response.getAge());
        assertEquals("Indore", response.getCity());
        assertEquals("yashu@example.com", response.getEmail());
        verify(studentRepository).save(any(StudentData.class));
    }

    @Test
    @DisplayName("updateStudent saves the updated student when the id exists")
    void shouldUpdateStudent_whenIdExists() {
        StudentData existingStudent = new StudentData();
        existingStudent.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
        when(studentRepository.save(existingStudent)).thenReturn(existingStudent);
        var request = studentRequest("Yashu", 22, "Pune", "yashu@example.com");

        StudentResponseDTO response = studentService.updateStudent(1L, request);

        assertEquals(1L, response.getId());
        assertEquals("Yashu", response.getName());
        assertEquals(22, response.getAge());
        assertEquals("Pune", response.getCity());
        assertEquals("yashu@example.com", response.getEmail());
        verify(studentRepository).findById(1L);
        verify(studentRepository).save(existingStudent);
    }

    @Test
    @DisplayName("updateStudent throws exception when the id does not exist")
    void shouldThrowException_whenUpdatingNonExistingStudent() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentNotFoundException ex = assertThrows(
                StudentNotFoundException.class,
                () -> studentService.updateStudent(
                        99L, studentRequest("Yashu", 22, "Pune", "yashu@example.com")));

        assertEquals("Student not found with id: 99", ex.getMessage());
        verify(studentRepository).findById(99L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("getStudentById returns DTO when student exists")
    void shouldReturnStudent_whenIdExists() {
        // Arrange
        StudentData student = new StudentData();
        student.setId(1L);
        student.setName("Yashu");
        student.setAge(21);
        student.setCity("Indore");
        student.setEmail("yashu@example.com");
        student.setPhone(9999999999L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        // Act
        StudentResponseDTO response = studentService.getStudentById(1L);

        // Assert
        assertEquals(Long.valueOf(1L), response.getId());
        assertEquals("Yashu", response.getName());
        assertEquals(21, response.getAge());
        assertEquals("Indore", response.getCity());
        assertEquals("yashu@example.com", response.getEmail());
        assertTrue(response.getCourses().isEmpty());

        verify(studentRepository).findById(1L);
    }

    @Test
    @DisplayName("getStudentById throws exception when student not found")
    void shouldThrowException_whenIdDoesNotExist() {
        // Arrange
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        StudentNotFoundException ex = assertThrows(
                StudentNotFoundException.class,
                () -> studentService.getStudentById(99L));

        assertEquals("Student not found with id: 99", ex.getMessage());
        verify(studentRepository).findById(99L);
    }
    @Test
    @DisplayName("deleteStudent deletes student and returns message when id exists")
    void shouldDeleteStudent_whenIdExists() {
        // Arrange
        StudentData student = new StudentData();
        student.setId(1L);
        student.setName("Yashu");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        // Act
        String result = studentService.deleteStudent(1L);

        // Assert
        assertEquals("Student Deleted", result);
        verify(studentRepository).findById(1L);
        verify(studentRepository).delete(student);
    }

    @Test
    @DisplayName("deleteStudent throws exception and does not delete when id not found")
    void shouldThrowException_whenDeletingNonExistingStudent() {
        // Arrange
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        StudentNotFoundException ex = assertThrows(
                StudentNotFoundException.class,
                () -> studentService.deleteStudent(99L));

        assertEquals("Student not found with id: 99", ex.getMessage());
        verify(studentRepository).findById(99L);
        verify(studentRepository, never()).delete(any());
    }

    private static StudentRequestDTO studentRequest(
            String name, int age, String city, String email) {
        var request = new StudentRequestDTO();
        ReflectionTestUtils.setField(request, "name", name);
        ReflectionTestUtils.setField(request, "age", age);
        ReflectionTestUtils.setField(request, "city", city);
        ReflectionTestUtils.setField(request, "email", email);
        return request;
    }
}