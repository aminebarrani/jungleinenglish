package com.fluently.lessonsservice.services;

import com.fluently.lessonsservice.client.CoursesServiceClient;
import com.fluently.lessonsservice.entities.Lesson;
import com.fluently.lessonsservice.repositories.LessonRepository;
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
public class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CoursesServiceClient coursesServiceClient;

    @InjectMocks
    private LessonService lessonService;

    // ─── CREATE (addOrUpdateLesson with id == null) ───────────────────────────────

    @Test
    @DisplayName("addOrUpdateLesson (create) - should trim title, verify course and save lesson")
    void addLesson_Success() {
        // Arrange
        Lesson input = makeLesson(null, "  Intro to Grammar  ", 10L, 1);
        Lesson saved  = makeLesson(1L,  "Intro to Grammar",    10L, 1);

        when(coursesServiceClient.courseExists(10L)).thenReturn(true);
        when(lessonRepository.existsByCourseIdAndOrderIndex(10L, 1)).thenReturn(false);
        when(lessonRepository.existsByCourseIdAndTitleIgnoreCase(10L, "Intro to Grammar")).thenReturn(false);
        when(lessonRepository.save(any(Lesson.class))).thenReturn(saved);

        // Act
        Lesson result = lessonService.addOrUpdateLesson(input);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Intro to Grammar", result.getTitle());

        // Verify title was trimmed before going to repo
        ArgumentCaptor<Lesson> captor = ArgumentCaptor.forClass(Lesson.class);
        verify(lessonRepository).save(captor.capture());
        assertEquals("Intro to Grammar", captor.getValue().getTitle());

        verify(coursesServiceClient, times(1)).courseExists(10L);
        verify(lessonRepository, times(1)).existsByCourseIdAndOrderIndex(10L, 1);
        verify(lessonRepository, times(1)).existsByCourseIdAndTitleIgnoreCase(10L, "Intro to Grammar");
    }

    @Test
    @DisplayName("addOrUpdateLesson (create) - should throw when course does not exist")
    void addLesson_Failure_CourseNotFound() {
        // Arrange
        Lesson input = makeLesson(null, "Lesson A", 99L, 1);
        when(coursesServiceClient.courseExists(99L)).thenReturn(false);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.addOrUpdateLesson(input));

        assertTrue(ex.getMessage().contains("Course not found with id: 99"));

        // save() must never be called
        verify(lessonRepository, never()).save(any());
    }

    @Test
    @DisplayName("addOrUpdateLesson (create) - should throw when order index is already taken in the course")
    void addLesson_Failure_OrderIndexAlreadyUsed() {
        // Arrange
        Lesson input = makeLesson(null, "Lesson A", 10L, 2);

        when(coursesServiceClient.courseExists(10L)).thenReturn(true);
        when(lessonRepository.existsByCourseIdAndOrderIndex(10L, 2)).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.addOrUpdateLesson(input));

        assertEquals("Order index already used in this course.", ex.getMessage());
        verify(lessonRepository, never()).save(any());
    }

    @Test
    @DisplayName("addOrUpdateLesson (create) - should throw when lesson title already exists in the course")
    void addLesson_Failure_TitleAlreadyExistsInCourse() {
        // Arrange
        Lesson input = makeLesson(null, "Duplicate Title", 10L, 3);

        when(coursesServiceClient.courseExists(10L)).thenReturn(true);
        when(lessonRepository.existsByCourseIdAndOrderIndex(10L, 3)).thenReturn(false);
        when(lessonRepository.existsByCourseIdAndTitleIgnoreCase(10L, "Duplicate Title")).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.addOrUpdateLesson(input));

        assertEquals("Lesson title already exists in this course.", ex.getMessage());
        verify(lessonRepository, never()).save(any());
    }

    // ─── UPDATE (addOrUpdateLesson with id != null) ───────────────────────────────

    @Test
    @DisplayName("addOrUpdateLesson (update) - should save updated lesson when no conflicts")
    void updateLesson_Success() {
        // Arrange — id is set, so it takes the update branch
        Lesson input = makeLesson(5L, "  Updated Title  ", 10L, 2);
        Lesson saved  = makeLesson(5L, "Updated Title",     10L, 2);

        when(lessonRepository.existsByCourseIdAndOrderIndexAndIdNot(10L, 2, 5L)).thenReturn(false);
        when(lessonRepository.existsByCourseIdAndTitleIgnoreCaseAndIdNot(10L, "Updated Title", 5L)).thenReturn(false);
        when(lessonRepository.save(any(Lesson.class))).thenReturn(saved);

        // Act
        Lesson result = lessonService.addOrUpdateLesson(input);

        // Assert
        assertNotNull(result);
        assertEquals(5L, result.getId());
        assertEquals("Updated Title", result.getTitle());

        // Course existence check must NOT happen on update
        verify(coursesServiceClient, never()).courseExists(any());
        verify(lessonRepository).save(any(Lesson.class));
    }

    @Test
    @DisplayName("addOrUpdateLesson (update) - should throw when order index conflicts with another lesson")
    void updateLesson_Failure_OrderIndexConflict() {
        // Arrange
        Lesson input = makeLesson(5L, "Good Title", 10L, 3);

        when(lessonRepository.existsByCourseIdAndOrderIndexAndIdNot(10L, 3, 5L)).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.addOrUpdateLesson(input));

        assertEquals("Order index already used in this course.", ex.getMessage());
        verify(lessonRepository, never()).save(any());
    }

    @Test
    @DisplayName("addOrUpdateLesson (update) - should throw when title conflicts with another lesson in the course")
    void updateLesson_Failure_TitleConflict() {
        // Arrange
        Lesson input = makeLesson(5L, "Taken Title", 10L, 4);

        when(lessonRepository.existsByCourseIdAndOrderIndexAndIdNot(10L, 4, 5L)).thenReturn(false);
        when(lessonRepository.existsByCourseIdAndTitleIgnoreCaseAndIdNot(10L, "Taken Title", 5L)).thenReturn(true);

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.addOrUpdateLesson(input));

        assertEquals("Lesson title already exists in this course.", ex.getMessage());
        verify(lessonRepository, never()).save(any());
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteLesson - should call deleteById with the given id")
    void deleteLesson_Success() {
        // Act
        lessonService.deleteLesson(7L);

        // Assert
        verify(lessonRepository, times(1)).deleteById(7L);
    }

    // ─── READ ────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findAllLessons - should return all lessons from the repository")
    void findAllLessons_ReturnsList() {
        // Arrange
        List<Lesson> all = List.of(
                makeLesson(1L, "Lesson One",   10L, 1),
                makeLesson(2L, "Lesson Two",   10L, 2),
                makeLesson(3L, "Lesson Three", 11L, 1)
        );
        when(lessonRepository.findAll()).thenReturn(all);

        // Act
        List<Lesson> result = lessonService.findAllLessons();

        // Assert
        assertEquals(3, result.size());
        verify(lessonRepository).findAll();
    }

    @Test
    @DisplayName("findLessonById - should return the lesson when it exists")
    void findLessonById_Success() {
        // Arrange
        Lesson existing = makeLesson(4L, "Present Tense", 10L, 3);
        when(lessonRepository.findById(4L)).thenReturn(Optional.of(existing));

        // Act
        Lesson result = lessonService.findLessonById(4L);

        // Assert
        assertNotNull(result);
        assertEquals(4L, result.getId());
        assertEquals("Present Tense", result.getTitle());
        verify(lessonRepository).findById(4L);
    }

    @Test
    @DisplayName("findLessonById - should throw RuntimeException when lesson is not found")
    void findLessonById_NotFound() {
        // Arrange
        when(lessonRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> lessonService.findLessonById(999L));

        assertTrue(ex.getMessage().contains("Lesson not found with id: 999"));
    }

    @Test
    @DisplayName("findLessonsByCourse - should return lessons ordered by orderIndex ascending")
    void findLessonsByCourse_ReturnsOrderedList() {
        // Arrange
        List<Lesson> ordered = List.of(
                makeLesson(1L, "First Lesson",  10L, 1),
                makeLesson(2L, "Second Lesson", 10L, 2)
        );
        when(lessonRepository.findByCourseIdOrderByOrderIndexAsc(10L)).thenReturn(ordered);

        // Act
        List<Lesson> result = lessonService.findLessonsByCourse(10L);

        // Assert
        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getOrderIndex());
        assertEquals(2, result.get(1).getOrderIndex());
        verify(lessonRepository).findByCourseIdOrderByOrderIndexAsc(10L);
    }

    @Test
    @DisplayName("countLessonsByCourse - should return the correct lesson count for a course")
    void countLessonsByCourse_ReturnsCount() {
        // Arrange
        when(lessonRepository.countByCourseId(10L)).thenReturn(5);

        // Act
        int count = lessonService.countLessonsByCourse(10L);

        // Assert
        assertEquals(5, count);
        verify(lessonRepository).countByCourseId(10L);
    }

    // ─── Helper ──────────────────────────────────────────────────────────────────

    /** Builds a minimal Lesson for reuse across tests. */
    private Lesson makeLesson(Long id, String title, Long courseId, Integer orderIndex) {
        Lesson l = new Lesson();
        l.setId(id);
        l.setTitle(title);
        l.setContent("Sample lesson content.");
        l.setVideoUrl("https://video.example.com/lesson.mp4");
        l.setDuration("30min");
        l.setCourseId(courseId);
        l.setOrderIndex(orderIndex);
        return l;
    }
}
