package com.example.student;

import com.example.student.dto.StudentRequest;
import com.example.student.dto.StudentResponse;
import com.example.student.dto.StudentUpdateRequest;
import com.example.student.exception.EntityNotFoundException;
import com.example.student.mapper.StudentMapperImpl;
import com.example.student.model.Student;
import com.example.student.repository.StudentRepository;
import com.example.student.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты StudentServiceImpl. База данных не нужна:
 * репозиторий заменён заглушкой Mockito, маппер используется настоящий.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository, new StudentMapperImpl());
    }

    private Student student(long id, String name, String surname) {
        Student s = new Student();
        s.setId(id);
        s.setName(name);
        s.setSurname(surname);
        s.setPhoneNumber("111");
        s.setEmail("old@mail.ru");
        return s;
    }

    @Test
    void saveReturnsIdFromDatabase() {
        // save "присваивает" id, как это сделала бы база
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        StudentResponse result = studentService.save(new StudentRequest("Анна", "Иванова", "123", "a@mail.ru"));

        assertEquals(10L, result.getId());
        assertEquals("Анна", result.getName());
    }

    @Test
    void findAllReturnsListAndCount() {
        when(studentRepository.findAll()).thenReturn(List.of(student(1, "A", "B"), student(2, "C", "D")));

        assertEquals(2, studentService.findAll().getTotalCount());
    }

    @Test
    void missingStudentGives404Exception() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> studentService.findById(99L));
        assertEquals("Student with ID 99 not found!", e.getMessage());
    }

    @Test
    void updateChangesOnlyFilledFields() {
        Student existing = student(1, "Petr", "Semenov");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        studentService.update(1L, new StudentUpdateRequest(null, "new@mail.ru"));

        assertEquals("111", existing.getPhoneNumber());     // телефон не передан - не изменился
        assertEquals("new@mail.ru", existing.getEmail());   // email изменился
    }

    @Test
    void deleteCallsRepository() {
        studentService.deleteById(5L);

        verify(studentRepository).deleteById(5L);
    }
}
