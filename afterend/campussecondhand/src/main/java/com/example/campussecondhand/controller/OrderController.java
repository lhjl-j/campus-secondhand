package com.example.campussecondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Order;
import com.example.campussecondhand.entity.Product;
import com.example.campussecondhand.entity.User;
import com.example.campussecondhand.repository.OrderRepository;
import com.example.campussecondhand.repository.ProductRepository;
import com.example.campussecondhand.repository.UserRepository;
import com.example.campussecondhand.security.AuthContext;
import com.example.campussecondhand.security.LoginUser;
import com.example.campussecondhand.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<?>> getMyOrders() {
        LoginUser me = AuthContext.requireLogin();
        Long userId = me.getUserId();
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", userId).or().eq("seller_id", userId);
        List<Order> orders = orderRepository.selectList(wrapper);

        // 转换为前端期望的格式
        List<Map<String, Object>> orderList = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> orderMap = new HashMap<>();
            orderMap.put("id", order.getOrderNo());
            orderMap.put("productId", order.getProductId());

            // 获取商品信息
            Product product = productRepository.selectById(order.getProductId());
            if (product != null) {
                orderMap.put("productTitle", product.getTitle());
                orderMap.put("productImage", product.getImages() != null ? product.getImages().split(",")[0] : "");
            } else {
                orderMap.put("productTitle", "商品已删除");
                orderMap.put("productImage", "");
            }

            orderMap.put("price", order.getPrice().toString());
            orderMap.put("status", order.getStatus());
            orderMap.put("createdAt", order.getCreatedTime().toString());
            orderMap.put("sellerId", order.getSellerId());

            // 获取卖家信息
            User seller = userRepository.selectById(order.getSellerId());
            orderMap.put("sellerName", seller != null ? seller.getUsername() : "未知卖家");

            orderList.add(orderMap);
        }

        return ResponseEntity.ok(ApiResponse.success("获取成功", orderList));
    }

    @GetMapping("/my/buyer")
    public ResponseEntity<ApiResponse<?>> getMyBuyerOrders() {
        LoginUser me = AuthContext.requireLogin();
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", me.getUserId());
        List<Order> orders = orderRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", orders));
    }

    @GetMapping("/my/seller")
    public ResponseEntity<ApiResponse<?>> getMySellerOrders() {
        LoginUser me = AuthContext.requireLogin();
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", me.getUserId());
        List<Order> orders = orderRepository.selectList(wrapper);
        return ResponseEntity.ok(ApiResponse.success("获取成功", orders));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getOrderById(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Order order = orderRepository.selectById(id);
        if (order == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "订单不存在"));
        }
        Long userId = me.getUserId();
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权访问此订单"));
        }
        return ResponseEntity.ok(ApiResponse.success("获取成功", order));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createOrder(@RequestBody Map<String, Long> request) {
        LoginUser me = AuthContext.requireLogin();

        Long productId = request.get("productId");
        if (productId == null) {
            return ResponseEntity.ok(ApiResponse.error(400, "商品ID不能为空"));
        }

        // 检查商品是否存在
        Product product = productRepository.selectById(productId);
        if (product == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "商品不存在"));
        }

        // 禁止买家下单自己发布的商品
        if (product.getUserId() != null && product.getUserId().equals(me.getUserId())) {
            return ResponseEntity.ok(ApiResponse.error(400, "不能购买自己发布的商品"));
        }

        // 获取买家ID
        Long buyerId = me.getUserId();

        // 创建订单 - 简化版本，不检查卖家是否存在
        Order order = new Order();
        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setProductId(productId);
        order.setBuyerId(buyerId);
        // 如果商品没有userId，使用买家ID作为卖家ID（简化处理）
        order.setSellerId(product.getUserId() != null ? product.getUserId() : buyerId);
        order.setPrice(product.getPrice());
        order.setStatus(0); // 0: 待处理
        order.setCreatedTime(java.time.LocalDateTime.now());

        // 同步更新商品状态为已售出
        try {
            productService.markAsSold(productId);
        } catch (Exception e) {
            // 忽略商品状态更新错误
        }

        orderRepository.insert(order);
        return ResponseEntity.ok(ApiResponse.success("创建成功", order));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateOrder(
            @PathVariable Long id,
            @RequestBody Order order) {
        LoginUser me = AuthContext.requireLogin();
        Order existingOrder = orderRepository.selectById(id);
        if (existingOrder == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "订单不存在"));
        }
        Long userId = me.getUserId();
        if (!existingOrder.getBuyerId().equals(userId) && !existingOrder.getSellerId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作此订单"));
        }

        // 检查订单状态是否变更为已完成
        if (order.getStatus() != null && order.getStatus() == 3 && existingOrder.getStatus() != 3) {
            // 同步更新商品状态为已售出
            Product product = productRepository.selectById(existingOrder.getProductId());
            if (product != null) {
                productService.markAsSold(product.getId());
            }
        }

        order.setId(id);
        orderRepository.updateById(order);
        return ResponseEntity.ok(ApiResponse.success("更新成功", order));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteOrder(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Order order = orderRepository.selectById(id);
        if (order == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "订单不存在"));
        }
        Long userId = me.getUserId();
        if (!order.getBuyerId().equals(userId) && !order.getSellerId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作此订单"));
        }
        orderRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
