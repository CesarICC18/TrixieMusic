package com.trixie.trixie_music_api.service.imlp;

import com.trixie.trixie_music_api.dto.request.CategoryFilterRequest;
import com.trixie.trixie_music_api.dto.request.CategoryRequest;
import com.trixie.trixie_music_api.dto.response.CategoryAdminResponse;
import com.trixie.trixie_music_api.dto.response.CategorySelectResponse;
import com.trixie.trixie_music_api.model.Category;
import com.trixie.trixie_music_api.repository.CategoryRepository;
import com.trixie.trixie_music_api.service.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.CATEGORY, detail = "Creación de categoría")
    public CategoryAdminResponse createCategory(CategoryRequest request) {
        String cleanName = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        Category category = Category.builder()
                .name(cleanName)
                .active(true)
                .build();

        return mapToAdminResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.CATEGORY, detail = "Actualización de categoría")
    public CategoryAdminResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        String cleanName = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(cleanName, id)) {
            throw new IllegalArgumentException("Ya existe otra categoría con ese nombre");
        }

        category.setName(cleanName);
        return mapToAdminResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.CATEGORY, detail = "Cambio de estado (activo/inactivo) de categoría")
    public void toggleCategoryStatus(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        category.setActive(!Boolean.TRUE.equals(category.getActive()));
        categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategorySelectResponse> getActiveCategoriesForSelect(String search) {
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        return categoryRepository.findActiveForSelect(cleanSearch);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryAdminResponse> getAllCategoriesAdmin(CategoryFilterRequest filter) {
        CategoryFilterRequest f = (filter != null) ? filter : new CategoryFilterRequest();

        Pageable pageable = PageRequest.of(Math.max(f.getPage(), 0), 5);
        String cleanSearch = (f.getSearch() != null && !f.getSearch().isBlank()) ? f.getSearch().trim() : null;

        return categoryRepository.findCategoriesWithFilters(cleanSearch, f.getActive(), pageable)
                .map(this::mapToAdminResponse);
    }

    private CategoryAdminResponse mapToAdminResponse(Category category) {
        return CategoryAdminResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .active(category.getActive())
                .build();
    }
}