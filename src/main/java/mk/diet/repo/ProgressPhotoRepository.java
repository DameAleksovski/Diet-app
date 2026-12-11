package mk.diet.repo;

import mk.diet.model.ProgressPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressPhotoRepository extends JpaRepository<ProgressPhoto, Long> {
    List<ProgressPhoto> findAllByOrderByDateDescIdDesc();

    List<ProgressPhoto> findAllByOrderByDateAscIdAsc();
}
