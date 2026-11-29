package lecture.eight.student;

import lecture.eight.student.model.Student;
import lecture.eight.student.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Модульный тест для проверки работы слоя репозитория {@link StudentRepository}.
 * <p>
 * Использует аннотацию {@link DataJpaTest}, которая поднимает контекст Spring
 * только с компонентами, необходимыми для тестирования JPA:
 * <ul>
 *     <li>Инициализирует встроенную базу данных (H2).</li>
 *     <li>Сканирует репозитории, аннотированные {@code @Repository}.</li>
 *     <li>Отключает остальные компоненты (веб, безопасность и т.п.).</li>
 * </ul>
 * </p>
 *
 * <h2>Назначение теста:</h2>
 * <ul>
 *     <li>Проверить корректность сохранения и последующего чтения сущности {@link Student}.</li>
 *     <li>Убедиться, что Spring Data JPA корректно управляет жизненным циклом сущностей.</li>
 *     <li>Подтвердить, что метод {@code findById()} возвращает сохранённую запись.</li>
 * </ul>
 *
 * <h2>Проверяемые аспекты:</h2>
 * <ul>
 *     <li>Автоматическая генерация идентификатора при сохранении студента.</li>
 *     <li>Корректность возврата сохранённых данных.</li>
 * </ul>
 *
 * <h2>Используемые технологии:</h2>
 * <ul>
 *     <li>Spring Boot Test — модуль для тестирования репозиториев.</li>
 *     <li>H2 — встроенная база данных для выполнения тестов в памяти.</li>
 *     <li>AssertJ — библиотека для выразительных утверждений (assertions).</li>
 *     <li>JUnit 5 (Jupiter) — платформа для выполнения тестов.</li>
 * </ul>
 *
 * @author Автор
 * @version 1.0
 * @see Student
 * @see StudentRepository
 */
@DataJpaTest
public class StudentRepositoryTest {

    /** Репозиторий студентов, автоматически внедрённый Spring. */
    @Autowired
    private StudentRepository repo;

    /**
     * Проверяет операцию сохранения и последующего извлечения объекта {@link Student}.
     * <p>
     * Шаги теста:
     * <ol>
     *     <li>Создаётся объект {@link Student} с именем "Alice".</li>
     *     <li>Он сохраняется в репозиторий с помощью {@code save()}.</li>
     *     <li>Затем производится поиск по ID с помощью {@code findById()}.</li>
     *     <li>Проверяется, что запись найдена и имя совпадает с ожидаемым.</li>
     * </ol>
     * </p>
     */
    @Test
    void saveAndFind() {
        var s = new Student();
        s.setName("Alice");
        var saved = repo.save(s);

        var found = repo.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Alice");
    }
}
