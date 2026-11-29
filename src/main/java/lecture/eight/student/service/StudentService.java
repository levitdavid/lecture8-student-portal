package lecture.eight.student.service;

import lecture.eight.student.model.Student;

import java.util.List;

/** Бизнес-логика работы со студентами. */
public interface StudentService {
    List<Student> findAll();

    /** Поиск по имени/фамилии; пустой запрос возвращает всех студентов. */
    List<Student> search(String query);

    Student save(Student student);

    Student findById(Long id);

    void deleteById(Long id);
}
