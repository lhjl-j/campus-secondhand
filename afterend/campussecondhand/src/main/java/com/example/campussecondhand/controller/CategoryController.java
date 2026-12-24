package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Category;
import com.example.campussecondhand.repository.CategoryRepository;
import com.example.campussecondhand.security.AuthContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllCategories() {
        List<Category> categories = categoryRepository.selectList(null);
        return ResponseEntity.ok(ApiResponse.success("获取成功", categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getCategoryById(@PathVariable Long id) {
        Category category = categoryRepository.selectById(id);
        if (category != null) {
            return ResponseEntity.ok(ApiResponse.success("获取成功", category));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "分类不存在"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createCategory(@RequestBody Category category) {
        AuthContext.requireAdmin();
        categoryRepository.insert(category);
        return ResponseEntity.ok(ApiResponse.success("创建成功", category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateCategory(
            @PathVariable Long id,
            @RequestBody Category category) {
        AuthContext.requireAdmin();
        category.setId(id);
        categoryRepository.updateById(category);
        return ResponseEntity.ok(ApiResponse.success("更新成功", category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteCategory(@PathVariable Long id) {
        AuthContext.requireAdmin();
        categoryRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    @GetMapping("/parent/{parentId}")
    public ResponseEntity<ApiResponse<?>> getCategoriesByParentId(@PathVariable Long parentId) {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        List<Category> categories = categoryRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", categories));
    }
}
