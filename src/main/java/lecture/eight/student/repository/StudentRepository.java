package lecture.eight.student.repository;

import lecture.eight.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc(String name, String surname);
}
