package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Favorite;
import com.example.campussecondhand.repository.FavoriteRepository;
import com.example.campussecondhand.security.AuthContext;
import com.example.campussecondhand.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<?>> getMyFavorites() {
        LoginUser me = AuthContext.requireLogin();
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", me.getUserId());
        List<Favorite> favorites = favoriteRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", favorites));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getFavoriteById(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Favorite favorite = favoriteRepository.selectById(id);
        if (favorite == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "收藏不存在"));
        }
        if (!favorite.getUserId().equals(me.getUserId())) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权访问此收藏"));
        }
        return ResponseEntity.ok(ApiResponse.success("获取成功", favorite));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createFavorite(@RequestBody Favorite favorite) {
        LoginUser me = AuthContext.requireLogin();
        favorite.setUserId(me.getUserId());
        favoriteRepository.insert(favorite);
        return ResponseEntity.ok(ApiResponse.success("收藏成功", favorite));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteFavorite(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Favorite favorite = favoriteRepository.selectById(id);
        if (favorite == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "收藏不存在"));
        }
        if (!favorite.getUserId().equals(me.getUserId())) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作此收藏"));
        }
        favoriteRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("取消收藏成功", null));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<?>> checkFavorite(@PathVariable Long productId) {
        LoginUser me = AuthContext.requireLogin();
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", me.getUserId()).eq("product_id", productId);
        Favorite favorite = favoriteRepository.selectOne(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", favorite != null));
    }
}
