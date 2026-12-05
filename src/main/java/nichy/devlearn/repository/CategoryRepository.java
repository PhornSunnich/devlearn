package nichy.devlearn.repository;

import nichy.devlearn.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByIdDesc();
    boolean existsByNameIgnoreCase(String name);
}