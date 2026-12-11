package mk.diet.repo;

import mk.diet.model.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    boolean existsByNameIgnoreCase(String name);

    List<FoodItem> findAllByOrderByCategoryAscNameAsc();

    List<FoodItem> findByNameContainingIgnoreCaseOrderByCategoryAscNameAsc(String q);
}
