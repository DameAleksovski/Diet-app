package mk.diet.service;

import mk.diet.model.Workout;
import mk.diet.repo.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FitnessService {

    private final WorkoutRepository workouts;

    public FitnessService(WorkoutRepository workouts) {
        this.workouts = workouts;
    }

    public Workout add(Workout w) {
        w.setId(null);
        return workouts.save(w);
    }

    public void delete(Long id) {
        workouts.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Workout> between(LocalDate from, LocalDate to) {
        return workouts.findByDateBetweenOrderByDateDescIdDesc(from, to);
    }

    /** Статистика за недела (понеделник–недела) што го содржи датумот. */
    @Transactional(readOnly = true)
    public FitnessStats week(LocalDate anyDay) {
        LocalDate monday = anyDay.with(DayOfWeek.MONDAY);
        return stats(between(monday, monday.plusDays(6)));
    }

    @Transactional(readOnly = true)
    public FitnessStats lastDays(LocalDate end, int days) {
        return stats(between(end.minusDays(days - 1L), end));
    }

    static FitnessStats stats(List<Workout> list) {
        return new FitnessStats(
                list.size(),
                (int) list.stream().map(Workout::getDate).distinct().count(),
                list.stream().mapToInt(Workout::minutes).sum(),
                list.stream().mapToInt(Workout::burned).sum());
    }
}
