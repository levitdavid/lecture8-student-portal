package lecture.eight.student;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import lecture.eight.student.service.StudentServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Модульный тест для проверки корректности работы сервиса {@link StudentServiceImpl}.
 * <p>
 * Использует имитацию (mock) репозитория {@link StudentRepository},
 * чтобы протестировать бизнес-логику сервиса в изоляции от базы данных.
 * </p>
 *
 * <h2>Назначение:</h2>
 * <ul>
 *     <li>Проверить, что сервис корректно делегирует вызовы методам репозитория.</li>
 *     <li>Убедиться, что CRUD-операции (создание, чтение, обновление, удаление)
 *     работают ожидаемым образом при взаимодействии с моком репозитория.</li>
 * </ul>
 *
 * <h2>Тестируемые аспекты:</h2>
 * <ul>
 *     <li>{@link StudentServiceImpl#findAll()} вызывает {@link StudentRepository#findAll()}.</li>
 *     <li>{@link StudentServiceImpl#findById(long)} возвращает найденную сущность.</li>
 *     <li>{@link StudentServiceImpl#save(Student)} сохраняет и возвращает объект без изменений.</li>
 *     <li>{@link StudentServiceImpl#deleteById(long)} вызывает удаление в репозитории.</li>
 * </ul>
 *
 * <h2>Используемые технологии:</h2>
 * <ul>
 *     <li>JUnit 5 (Jupiter) — для написания и выполнения тестов.</li>
 *     <li>Mockito — для создания имитаций зависимостей (mock-объектов).</li>
 *     <li>AssertJ — для лаконичных и читаемых проверок результатов (assertions).</li>
 * </ul>
 *
 * <h2>Преимущества данного подхода:</h2>
 * <ul>
 *     <li>Тестирование бизнес-логики без реальной базы данных.</li>
 *     <li>Высокая скорость выполнения тестов.</li>
 *     <li>Изоляция кода сервиса от слоя данных.</li>
 * </ul>
 *
 * @author Автор
 * @version 1.0
 * @see StudentServiceImpl
 * @see StudentRepository
 * @see Student
 */
public class StudentServiceImplTest {

    /**
     * Проверяет, что все базовые CRUD-операции сервиса
     * корректно делегируются репозиторию.
     * <p>
     * Шаги теста:
     * <ol>
     *     <li>Создаётся мок-репозиторий студентов.</li>
     *     <li>Инициализируется экземпляр {@link StudentServiceImpl} с этим моком.</li>
     *     <li>Настраиваются возвращаемые значения методов репозитория через {@code when(...)}.</li>
     *     <li>Выполняются вызовы методов сервиса и проверяются результаты через {@code assertThat(...)}.</li>
     *     <li>Проверяется, что {@code deleteById()} действительно был вызван.</li>
     * </ol>
     * </p>
     */
    @Test
    void basicCrudDelegatesToRepo() {
        var repo = mock(StudentRepository.class);
        var svc = new StudentServiceImpl(repo);

        var s = new Student(); s.setId(1L);
        when(repo.findAll()).thenReturn(List.of(s));
        when(repo.findById(1L)).thenReturn(Optional.of(s));
        when(repo.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(svc.findAll()).hasSize(1);
        assertThat(svc.findById(1L)).isNotNull();
        assertThat(svc.save(s)).isSameAs(s);
        svc.deleteById(1L);
        verify(repo).deleteById(1L);
    }
}
