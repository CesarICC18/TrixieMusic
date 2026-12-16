package com.trixie.trixie_music_api.controller;

import com.trixie.trixie_music_api.annotation.Auditar;
import com.trixie.trixie_music_api.dto.request.CategoryFilterRequest;
import com.trixie.trixie_music_api.dto.request.CategoryRequest;
import com.trixie.trixie_music_api.dto.response.CategoryAdminResponse;
import com.trixie.trixie_music_api.dto.response.CategorySelectResponse;
import com.trixie.trixie_music_api.model.enums.AuditAction;
import com.trixie.trixie_music_api.model.enums.AuditEntity;
import com.trixie.trixie_music_api.service.CategoryService;
import com.trixie.trixie_music_api.util.JSendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/select")
    public ResponseEntity<JSendResponse<List<CategorySelectResponse>>> getActiveCategoriesForSelect(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(JSendResponse.success(
                categoryService.getActiveCategoriesForSelect(search)));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<JSendResponse<Page<CategoryAdminResponse>>> getAllCategoriesAdmin(
            @ModelAttribute CategoryFilterRequest filter) {
        return ResponseEntity.ok(JSendResponse.success(
                categoryService.getAllCategoriesAdmin(filter)));
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.CREATE, entity = AuditEntity.CATEGORY, detail = "Categoría creada")
    public ResponseEntity<JSendResponse<CategoryAdminResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        CategoryAdminResponse created = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(JSendResponse.success(created));
    }

    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.CATEGORY, detail = "Categoría actualizada")
    public ResponseEntity<JSendResponse<CategoryAdminResponse>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(JSendResponse.success(
                categoryService.updateCategory(id, request)));
    }

    @PatchMapping("/admin/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Auditar(action = AuditAction.UPDATE, entity = AuditEntity.CATEGORY, detail = "Estado de categoría cambiado")
    public ResponseEntity<JSendResponse<String>> toggleCategoryStatus(@PathVariable UUID id) {
        categoryService.toggleCategoryStatus(id);
        return ResponseEntity.ok(JSendResponse.success(
                "Estado de la categoría actualizado correctamente."));
    }
}
