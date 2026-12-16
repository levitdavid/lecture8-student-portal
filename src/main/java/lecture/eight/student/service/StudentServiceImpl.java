package lecture.eight.student.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// Реализация StudentService через репозиторий
@Service
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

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
        // пустой поиск — показываем всех
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim();
        return studentRepository.findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrderByIdAsc(q, q);
    }

    @Override
    public Student save(Student student) {
        // убираем лишние пробелы в имени и фамилии
        if (student.getName() != null) student.setName(student.getName().trim());
        if (student.getSurname() != null) student.setSurname(student.getSurname().trim());
        boolean isNew = student.getId() == 0;
        Student saved = studentRepository.save(student);
        log.info("{} студент id={}: {} {}", isNew ? "Добавлен" : "Изменён", saved.getId(), saved.getName(), saved.getSurname());
        return saved;
    }

    @Override
    public Student findById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        studentRepository.deleteById(id);
        log.info("Удалён студент id={}", id);
    }
}
