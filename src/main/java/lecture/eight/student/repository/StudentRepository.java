package lecture.eight.student.repository;

import lecture.eight.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Работа с таблицей students
public interface StudentRepository extends JpaRepository<Student, Long> {

    // поиск по части имени или фамилии без учёта регистра
    List<Student> findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc(String name, String surname);
}
