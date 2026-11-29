package lecture.eight.student;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

/** Тесты репозитория студентов на H2. */
@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repo;

    private Student student(String name, String surname) {
        Student s = new Student();
        s.setName(name);
        s.setSurname(surname);
        return repo.save(s);
    }

    @Test
    void saveAndFind() {
        Student saved = student("Alice", "Cooper");
        assertThat(repo.findById(saved.getId())).get()
                .extracting(Student::getName).isEqualTo("Alice");
    }

    @Test
    void searchByNameOrSurnameIgnoringCase() {
        student("Zoltan", "Kovacs");
        student("Maria", "Zoltanova");
        assertThat(repo.findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc("zoltan", "zoltan"))
                .hasSize(2);
    }
}
