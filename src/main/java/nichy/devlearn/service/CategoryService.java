package nichy.devlearn.service;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.dto.CategoryRequest;
import nichy.devlearn.dto.CategoryResponse;
import nichy.devlearn.entity.Category;
import nichy.devlearn.exception.ResourceNotFoundException;
import nichy.devlearn.repository.CategoryRepository;
import nichy.devlearn.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final ActivityLogService activityLogService;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Category already exists: " + name);
        }

        Category saved = categoryRepository.save(Category.builder()
                .name(name)
                .description(request.description() != null ? request.description().trim() : null)
                .build());

        activityLogService.log(
                "CREATE",
                "CATEGORY",
                String.valueOf(saved.getId()),
                "Created category '" + saved.getName() + "'"
        );

        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Category already exists: " + name);
        }

        category.setName(name);
        category.setDescription(request.description() != null ? request.description().trim() : null);

        Category saved = categoryRepository.save(category);

        activityLogService.log(
                "UPDATE",
                "CATEGORY",
                String.valueOf(saved.getId()),
                "Updated category '" + saved.getName() + "'"
        );

        return toResponse(saved);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (courseRepository.existsByCategoryId(id)) {
            throw new IllegalArgumentException("Cannot delete category because courses are still assigned to it.");
        }

        String name = category.getName();
        categoryRepository.delete(category);

        activityLogService.log(
                "DELETE",
                "CATEGORY",
                String.valueOf(id),
                "Deleted category '" + name + "'"
        );
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}