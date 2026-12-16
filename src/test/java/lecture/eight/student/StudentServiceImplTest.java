package lecture.eight.student;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import lecture.eight.student.service.StudentServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Тесты сервиса студентов без базы, репозиторий подменён моком
class StudentServiceImplTest {

    private final StudentRepository repo = mock(StudentRepository.class);
    private final StudentServiceImpl svc = new StudentServiceImpl(repo);

    @Test
    void basicCrudDelegatesToRepo() {
        Student s = new Student();
        s.setId(1L);
        when(repo.findAll()).thenReturn(List.of(s));
        when(repo.findById(1L)).thenReturn(Optional.of(s));
        when(repo.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(svc.findAll()).hasSize(1);
        assertThat(svc.findById(1L)).isNotNull();
        assertThat(svc.save(s)).isSameAs(s);
        svc.deleteById(1L);
        verify(repo).deleteById(1L);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(repo.findById(5L)).thenReturn(Optional.empty());
        assertThat(svc.findById(5L)).isNull();
    }

    @Test
    void saveTrimsNameAndSurname() {
        Student s = new Student();
        s.setName("  Ivan ");
        s.setSurname(" Petrov  ");
        when(repo.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));
        Student saved = svc.save(s);
        assertThat(saved.getName()).isEqualTo("Ivan");
        assertThat(saved.getSurname()).isEqualTo("Petrov");
    }

    @Test
    void searchWithBlankQueryReturnsAll() {
        when(repo.findAll()).thenReturn(List.of(new Student(), new Student()));
        assertThat(svc.search(null)).hasSize(2);
        assertThat(svc.search("   ")).hasSize(2);
        verify(repo, never()).findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc(any(), any());
    }

    @Test
    void searchTrimsQuery() {
        when(repo.findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc("pet", "pet"))
                .thenReturn(List.of(new Student()));
        assertThat(svc.search("  pet ")).hasSize(1);
    }
}
