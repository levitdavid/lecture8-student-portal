package lecture.eight.student.service;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Реализация {@link StudentService} поверх {@link StudentRepository}. */
@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    @Override
    public List<Student> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim();
        return studentRepository.findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc(q, q);
    }

    @Override
    public Student save(Student student) {
        if (student.getName() != null) student.setName(student.getName().trim());
        if (student.getSurname() != null) student.setSurname(student.getSurname().trim());
        return studentRepository.save(student);
    }

    @Override
    public Student findById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        studentRepository.deleteById(id);
    }
}
