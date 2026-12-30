package com.wtn.testing;

import com.wtn.testing.exception.StudentNotFoundException;
import com.wtn.testing.model.Student;
import com.wtn.testing.repository.StudentRepository;
import com.wtn.testing.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    void testCreateStudent() {
        Student input = new Student(null, "Aarav Sharma", "CSE", "aarav@example.com", 90.0);
        Student saved = new Student(1L, "Aarav Sharma", "CSE", "aarav@example.com", 90.0);

        when(repository.save(input)).thenReturn(saved);

        Student result = service.createStudent(input);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        assertEquals("Aarav Sharma", result.getStudentName());
        verify(repository, times(1)).save(input);
    }

    @Test
    void testGetStudentById_Success() {
        Student student = new Student(1L, "Priya Reddy", "ECE", "priya@example.com", 88.0);
        when(repository.findById(1L)).thenReturn(Optional.of(student));

        Student result = service.getStudentById(1L);

        assertEquals("Priya Reddy", result.getStudentName());
        verify(repository).findById(1L);
    }

    @Test
    void testGetStudentById_NotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.getStudentById(99L));
        verify(repository).findById(99L);
    }

    @Test
    void testDeleteStudent_Success() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteStudent(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void testDeleteStudent_NotFound() {
        when(repository.existsById(42L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> service.deleteStudent(42L));
        verify(repository, never()).deleteById(42L);
    }
}
