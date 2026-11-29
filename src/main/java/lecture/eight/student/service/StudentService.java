package lecture.eight.student.service;

import lecture.eight.student.model.Student;

import java.util.List;

public interface StudentService {
    List<Student> findAll();

    List<Student> search(String query);

    Student save(Student student);

    Student findById(Long id);

    void deleteById(Long id);
}
