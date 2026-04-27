package com.fluently.coursesservice.services;

import com.fluently.coursesservice.entities.Course;
import com.fluently.coursesservice.entities.CourseLevel;
import com.fluently.coursesservice.repositories.CourseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    // ─── CREATE ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createCourse - should save and return the course when name is unique")
    void createCourse_Success() {
        // Arrange
        Course input = makeCourse(null, "  English Basics  ", CourseLevel.BEGINNER);
        Course saved  = makeCourse(1L,  "English Basics",    CourseLevel.BEGINNER);

        when(courseRepository.existsByNameIgnoreCase("English Basics")).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(saved);

        // Act
        Course result = courseService.createCourse(input);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("English Basics", result.getName());

        // Verify name was trimmed before the duplicate check
        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(courseRepository).save(captor.capture());
        assertEquals("English Basics", captor.getValue().getName());

        verify(courseRepository, times(1)).existsByNameIgnoreCase("English Basics");
    }

    @Test
    @DisplayName("createCourse - should throw RuntimeException when course name already exists")
    void createCourse_Failure_NameAlreadyExists() {
        // Arrange
        Course input = makeCourse(null, "English Basics", CourseLevel.BEGINNER);
        when(courseRepository.existsByNameIgnoreCase("English Basics")).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.createCourse(input));

        assertEquals("Course name already exists.", ex.getMessage());

        // save() must never be called
        verify(courseRepository, never()).save(any());
    }

    // ─── READ ────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getCourse - should return the course when it exists")
    void getCourse_Success() {
        // Arrange
        Course existing = makeCourse(5L, "Advanced Speaking", CourseLevel.ADVANCED);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(existing));

        // Act
        Course result = courseService.getCourse(5L);

        // Assert
        assertNotNull(result);
        assertEquals(5L, result.getId());
        assertEquals("Advanced Speaking", result.getName());
        verify(courseRepository).findById(5L);
    }

    @Test
    @DisplayName("getCourse - should throw RuntimeException when course is not found")
    void getCourse_NotFound() {
        // Arrange
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.getCourse(99L));

        assertTrue(ex.getMessage().contains("Course not found with id: 99"));
    }

    @Test
    @DisplayName("getAllCourses - should return the full list")
    void getAllCourses_ReturnsList() {
        // Arrange
        List<Course> courses = List.of(
                makeCourse(1L, "Course A", CourseLevel.BEGINNER),
                makeCourse(2L, "Course B", CourseLevel.INTERMEDIATE)
        );
        when(courseRepository.findAll()).thenReturn(courses);

        // Act
        List<Course> result = courseService.getAllCourses();

        // Assert
        assertEquals(2, result.size());
        verify(courseRepository).findAll();
    }

    @Test
    @DisplayName("getAllCourses(search, level) - should delegate to findFiltered with trimmed search")
    void getAllCourses_Filtered_ReturnsList() {
        // Arrange
        List<Course> filtered = List.of(makeCourse(1L, "English Basics", CourseLevel.BEGINNER));
        when(courseRepository.findFiltered("english", CourseLevel.BEGINNER)).thenReturn(filtered);

        // Act
        List<Course> result = courseService.getAllCourses(" english ", CourseLevel.BEGINNER);

        // Assert
        assertEquals(1, result.size());
        // search string must be trimmed before reaching repository
        verify(courseRepository).findFiltered("english", CourseLevel.BEGINNER);
    }

    @Test
    @DisplayName("getAllCourses(null, null) - should pass nulls straight to findFiltered")
    void getAllCourses_Filtered_NullParams() {
        // Arrange
        when(courseRepository.findFiltered(null, null)).thenReturn(List.of());

        // Act
        List<Course> result = courseService.getAllCourses(null, null);

        // Assert
        assertNotNull(result);
        verify(courseRepository).findFiltered(null, null);
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateCourse - should update all fields and save when name is unique")
    void updateCourse_Success() {
        // Arrange
        Course existing = makeCourse(3L, "Old Name", CourseLevel.BEGINNER);
        Course updates  = makeCourse(null, "  New Name  ", CourseLevel.ADVANCED);
        updates.setDescription("Updated description");
        updates.setDuration("8h");
        updates.setImageUrl("https://img.example.com/new.png");

        Course saved = makeCourse(3L, "New Name", CourseLevel.ADVANCED);
        saved.setDescription("Updated description");
        saved.setDuration("8h");

        when(courseRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(courseRepository.existsByNameIgnoreCaseAndIdNot("New Name", 3L)).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(saved);

        // Act
        Course result = courseService.updateCourse(3L, updates);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("New Name", result.getName());

        // Verify fields were set on the existing entity before save
        ArgumentCaptor<Course> captor = ArgumentCaptor.forClass(Course.class);
        verify(courseRepository).save(captor.capture());
        assertEquals("New Name", captor.getValue().getName());
        assertEquals(CourseLevel.ADVANCED, captor.getValue().getLevel());
    }

    @Test
    @DisplayName("updateCourse - should throw when updated name conflicts with another course")
    void updateCourse_Failure_NameConflict() {
        // Arrange
        Course existing = makeCourse(3L, "Old Name", CourseLevel.BEGINNER);
        Course updates  = makeCourse(null, "Taken Name", CourseLevel.BEGINNER);

        when(courseRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(courseRepository.existsByNameIgnoreCaseAndIdNot("Taken Name", 3L)).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.updateCourse(3L, updates));

        assertEquals("Course name already exists.", ex.getMessage());
        verify(courseRepository, never()).save(any());
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteCourse - should find and delete the course when it exists")
    void deleteCourse_Success() {
        // Arrange
        Course existing = makeCourse(10L, "To Delete", CourseLevel.INTERMEDIATE);
        when(courseRepository.findById(10L)).thenReturn(Optional.of(existing));

        // Act
        courseService.deleteCourse(10L);

        // Assert
        verify(courseRepository).delete(existing);
    }

    @Test
    @DisplayName("deleteCourse - should throw RuntimeException when course does not exist")
    void deleteCourse_NotFound() {
        // Arrange
        when(courseRepository.findById(42L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> courseService.deleteCourse(42L));

        assertTrue(ex.getMessage().contains("Course not found with id: 42"));
        verify(courseRepository, never()).delete(any());
    }

    // ─── Helper ──────────────────────────────────────────────────────────────────

    /** Builds a minimal Course for reuse across tests. */
    private Course makeCourse(Long id, String name, CourseLevel level) {
        Course c = new Course();
        c.setId(id);
        c.setName(name);
        c.setDescription("Sample description");
        c.setDuration("5h");
        c.setLevel(level);
        c.setImageUrl("https://img.example.com/course.png");
        c.setProfessorId("prof-001");
        return c;
    }
}
