package mk.diet.repo;

import mk.diet.model.WeightEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, Long> {
    List<WeightEntry> findAllByOrderByDateDesc();

    List<WeightEntry> findAllByOrderByDateAsc();

    Optional<WeightEntry> findByDate(LocalDate date);

    Optional<WeightEntry> findFirstByOrderByDateDesc();
}
