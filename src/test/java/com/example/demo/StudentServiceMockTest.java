package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.StudentRequestDTO;
import com.example.demo.dto.StudentResponseDTO;

import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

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
        var ex = assertThrows(
                com.example.demo.exception.StudentNotFoundException.class,
                () -> studentService.getStudentById(99L));        assertEquals("Student not found with id: 99", ex.getMessage());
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

        // 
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

        var ex = assertThrows(
                com.example.demo.exception.StudentNotFoundException.class,
                () -> studentService.deleteStudent(99L));


        assertEquals("Student not found with id: 99", ex.getMessage());
        verify(studentRepository).findById(99L);
        verify(studentRepository, never()).delete(any());
    }

    @Test
    @DisplayName("updateStudent updates student when ID exists")
    void shouldUpdateStudent_whenIdExists() {

        // Arrange: Existing student
        StudentData student = new StudentData();
        student.setId(1L);
        student.setName("Old Name");
        student.setAge(20);
        student.setCity("Bhopal");
        student.setEmail("old@gmail.com");
        student.setPhone(9876543210L);

        // New student details
        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("New Name");
        request.setAge(21);
        request.setCity("Indore");
        request.setEmail("new@gmail.com");
        request.setPhone(9999999999L);

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        when(studentRepository.save(any(StudentData.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        StudentResponseDTO response =
                studentService.updateStudent(1L, request);

        // Assert
        assertEquals("New Name", response.getName());
        assertEquals(21, response.getAge());
        assertEquals("Indore", response.getCity());
        assertEquals("new@gmail.com", response.getEmail());

        verify(studentRepository).findById(1L);
        verify(studentRepository).save(student);
    }

    @Test
    @DisplayName("saveStudent saves the request come frome student response DTO")
    void shouldSaveStudentAndReturnResponse() {

        when(studentRepository.save(any(StudentData.class))).thenAnswer(invocation -> {
            StudentData savedStudent = invocation.getArgument(0);
            savedStudent.setId(2L);
            return savedStudent;

        });

        StudentRequestDTO request = new StudentRequestDTO();
        request.setName("Asha");
        request.setAge(20);
        request.setCity("Indore");
        request.setEmail("asha@example.com");
        request.setPhone(9876543210L);

        StudentResponseDTO response = studentService.saveStudent(request);

        // Assert
        assertEquals(2L, response.getId());
        assertEquals("Asha", response.getName());
        assertEquals(20, response.getAge());
        assertEquals("Indore", response.getCity());
        assertEquals("asha@example.com", response.getEmail());
        assertEquals(Long.valueOf(9876543210L), response.getPhone());

        verify(studentRepository).save(any(StudentData.class));
    }

    @Test
    void shouldThrowException_whenUpdatingNonExistingStudent() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        StudentRequestDTO request = new StudentRequestDTO();

        var ex = assertThrows(
                com.example.demo.exception.StudentNotFoundException.class,
                () -> studentService.updateStudent(99L, request));

        assertEquals("Student not found with id: 99", ex.getMessage());
        verify(studentRepository).findById(99L);
        verify(studentRepository, never()).save(any(StudentData.class));
    }
}






