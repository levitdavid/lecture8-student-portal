package lecture.eight.student.service;

import lecture.eight.student.model.Student;

import java.util.List;

// Что можно делать со студентами
public interface StudentService {
    List<Student> findAll();

    // поиск по имени или фамилии, пустой запрос — все студенты
    List<Student> search(String query);

    Student save(Student student);

    Student findById(Long id);

    void deleteById(Long id);
}
