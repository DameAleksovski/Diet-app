package mk.diet.repo;

import mk.diet.model.FoodEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FoodEntryRepository extends JpaRepository<FoodEntry, Long> {
    List<FoodEntry> findByDateOrderByMealTypeAscIdAsc(LocalDate date);

    List<FoodEntry> findByDateBetween(LocalDate from, LocalDate to);
}
