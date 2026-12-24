package com.example.campussecondhand.controller;

import com.example.campussecondhand.common.ApiResponse;
import com.example.campussecondhand.entity.Message;
import com.example.campussecondhand.security.AuthContext;
import com.example.campussecondhand.security.LoginUser;
import com.example.campussecondhand.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/received")
    public ResponseEntity<ApiResponse<?>> receivedMessages() {
        LoginUser me = AuthContext.requireLogin();
        List<Message> messages = messageService.findByReceiverId(me.getUserId());
        return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
    }

    @GetMapping("/sent")
    public ResponseEntity<ApiResponse<?>> sentMessages() {
        LoginUser me = AuthContext.requireLogin();
        List<Message> messages = messageService.findBySenderId(me.getUserId());
        return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<ApiResponse<?>> conversation(@PathVariable Long otherUserId) {
        LoginUser me = AuthContext.requireLogin();
        List<Message> messages = messageService.findConversation(me.getUserId(), otherUserId);
        return ResponseEntity.ok(ApiResponse.success("获取成功", messages));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<?>> unreadCount() {
        LoginUser me = AuthContext.requireLogin();
        int count = messageService.countUnread(me.getUserId());
        return ResponseEntity.ok(ApiResponse.success("获取成功", Map.of("count", count)));
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<?>> send(@RequestBody Map<String, Object> params) {
        try {
            LoginUser me = AuthContext.requireLogin();

            Message message = new Message();
            message.setSenderId(me.getUserId());
            message.setReceiverId(Long.valueOf(params.get("receiverId").toString()));
            if (params.get("productId") != null) {
                message.setProductId(Long.valueOf(params.get("productId").toString()));
            }
            message.setContent((String) params.get("content"));

            Message sent = messageService.send(message);
            return ResponseEntity.ok(ApiResponse.success("发送成功", sent));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error(500, "发送失败: " + e.getMessage()));
        }
    }

    @PutMapping("/read/{id}")
    public ResponseEntity<ApiResponse<?>> markAsRead(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Message message = messageService.findById(id);
        if (message == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
        }
        Long userId = me.getUserId();
        if (!message.getSenderId().equals(userId) && !message.getReceiverId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
        }
        boolean success = messageService.markAsRead(id);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("已标记为已读", null));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<?>> markAllAsRead() {
        LoginUser me = AuthContext.requireLogin();
        messageService.markAllAsRead(me.getUserId());
        return ResponseEntity.ok(ApiResponse.success("已全部标记为已读", null));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Long id) {
        LoginUser me = AuthContext.requireLogin();
        Message message = messageService.findById(id);
        if (message == null) {
            return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
        }
        Long userId = me.getUserId();
        if (!message.getSenderId().equals(userId) && !message.getReceiverId().equals(userId)) {
            return ResponseEntity.ok(ApiResponse.error(403, "无权操作"));
        }

        int deleted = messageService.delete(id);
        if (deleted > 0) {
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        }
        return ResponseEntity.ok(ApiResponse.error(404, "消息不存在"));
    }
}
