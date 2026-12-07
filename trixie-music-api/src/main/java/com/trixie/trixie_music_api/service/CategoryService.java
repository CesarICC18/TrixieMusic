package com.trixie.trixie_music_api.service;

import com.trixie.trixie_music_api.dto.request.CategoryFilterRequest;
import com.trixie.trixie_music_api.dto.request.CategoryRequest;
import com.trixie.trixie_music_api.dto.response.CategoryAdminResponse;
import com.trixie.trixie_music_api.dto.response.CategorySelectResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    CategoryAdminResponse createCategory(CategoryRequest request);

    CategoryAdminResponse updateCategory(UUID id, CategoryRequest request);

    void toggleCategoryStatus(UUID id);

    List<CategorySelectResponse> getActiveCategoriesForSelect(String search);

    Page<CategoryAdminResponse> getAllCategoriesAdmin(CategoryFilterRequest filter);
}
