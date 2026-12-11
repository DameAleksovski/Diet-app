package mk.diet.repo;

import mk.diet.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    List<Workout> findByDateOrderByIdAsc(LocalDate date);

    List<Workout> findByDateBetweenOrderByDateDescIdDesc(LocalDate from, LocalDate to);
}
