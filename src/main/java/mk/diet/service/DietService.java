package mk.diet.service;

import mk.diet.model.FoodEntry;
import mk.diet.model.UserProfile;
import mk.diet.model.WeightEntry;
import mk.diet.repo.FoodEntryRepository;
import mk.diet.repo.UserProfileRepository;
import mk.diet.repo.WeightEntryRepository;
import mk.diet.repo.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class DietService {

    private final FoodEntryRepository foods;
    private final WeightEntryRepository weights;
    private final UserProfileRepository profiles;
    private final WorkoutRepository workouts;

    public DietService(FoodEntryRepository foods, WeightEntryRepository weights, UserProfileRepository profiles,
                       WorkoutRepository workouts) {
        this.foods = foods;
        this.weights = weights;
        this.profiles = profiles;
        this.workouts = workouts;
    }

    // ---------- Профил ----------

    @Transactional(readOnly = true)
    public UserProfile getProfile() {
        return profiles.findById(1L).orElseGet(UserProfile::new);
    }

    public UserProfile saveProfile(UserProfile profile) {
        profile.setId(1L);
        return profiles.save(profile);
    }

    // ---------- Храна / калории ----------

    @Transactional(readOnly = true)
    public DailySummary dailySummary(LocalDate date) {
        return new DailySummary(date, foods.findByDateOrderByMealTypeAscIdAsc(date),
                workouts.findByDateOrderByIdAsc(date), getProfile().getDailyCalorieGoal());
    }

    public FoodEntry addFood(FoodEntry entry) {
        entry.setId(null);
        return foods.save(entry);
    }

    public void deleteFood(Long id) {
        foods.deleteById(id);
    }

    /** Калории по ден за последните {@code days} дена (заклучно со {@code end}). */
    @Transactional(readOnly = true)
    public List<DayCalories> caloriesHistory(LocalDate end, int days) {
        LocalDate start = end.minusDays(days - 1L);
        Map<LocalDate, Integer> byDay = foods.findByDateBetween(start, end).stream()
                .collect(Collectors.groupingBy(FoodEntry::getDate, Collectors.summingInt(FoodEntry::getCalories)));
        int goal = getProfile().getDailyCalorieGoal();
        List<DayCalories> result = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            result.add(new DayCalories(d, byDay.getOrDefault(d, 0), goal));
        }
        return result;
    }

    // ---------- Тежина ----------

    @Transactional(readOnly = true)
    public List<WeightEntry> weightHistory() {
        return weights.findAllByOrderByDateDesc();
    }

    @Transactional(readOnly = true)
    public List<WeightEntry> weightHistoryAsc() {
        return weights.findAllByOrderByDateAsc();
    }

    @Transactional(readOnly = true)
    public Optional<WeightEntry> weightOn(LocalDate date) {
        return weights.findByDate(date);
    }

    @Transactional(readOnly = true)
    public Optional<WeightEntry> latestWeight() {
        return weights.findFirstByOrderByDateDesc();
    }

    /** Ако веќе постои мерење за тој ден, се заменува. */
    public WeightEntry saveWeight(WeightEntry entry) {
        WeightEntry target = weights.findByDate(entry.getDate()).orElseGet(WeightEntry::new);
        target.setDate(entry.getDate());
        target.setWeightKg(entry.getWeightKg());
        target.setNote(entry.getNote());
        return weights.save(target);
    }

    public void deleteWeight(Long id) {
        weights.deleteById(id);
    }
}
