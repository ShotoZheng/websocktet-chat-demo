package com.shoto.websocket.controller;

import com.shoto.websocket.model.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class UserChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 处理用户加入 - 简化版本
     */
    @MessageMapping("/chat.addUser")
    public void addUser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        String username = chatMessage.getFrom();
        String sessionId = headerAccessor.getSessionId();

        System.out.println("用户加入 - 用户名: " + username + ", SessionId: " + sessionId);

        headerAccessor.getSessionAttributes().put("username", username);

        // 发送欢迎消息
        sendWelcomeMessage(username);
    }

    /**
     * 处理发送消息
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        String username = (String) headerAccessor.getSessionAttributes().get("username");

        if (username == null) {
            System.err.println("错误: 无法获取用户信息");
            return;
        }

        System.out.println("处理消息 - 用户: " + username + ", 内容: " + chatMessage.getContent());

        // 设置时间戳
        chatMessage.setTimestamp(getCurrentTimestamp());

        // 发送用户消息
        sendToUser(username, chatMessage);

        // 发送自动回复
        if (!chatMessage.getFrom().equals("系统")) {
            sendAutoReply(username, chatMessage.getContent());
        }
    }

    /**
     * 发送欢迎消息
     */
    private void sendWelcomeMessage(String username) {
        ChatMessage welcomeMessage = new ChatMessage();
        welcomeMessage.setFrom("系统");
        welcomeMessage.setContent("欢迎 " + username + " 来到聊天室！");
        welcomeMessage.setTimestamp(getCurrentTimestamp());

        System.out.println("准备发送欢迎消息给用户: " + username);

        // 使用 convertAndSendToUser
        sendToUser(username, welcomeMessage);
    }

    /**
     * 发送自动回复
     */
    private void sendAutoReply(String username, String userMessage) {
        try {
            Thread.sleep(1000); // 1秒延迟

            ChatMessage autoReply = new ChatMessage();
            autoReply.setFrom("自动回复机器人");
            autoReply.setContent(generateAutoReply(userMessage));
            autoReply.setTimestamp(getCurrentTimestamp());

            sendToUser(username, autoReply);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 发送消息给指定用户
     */
    private void sendToUser(String username, ChatMessage message) {
        try {
            // 关键: 使用 convertAndSendToUser
            messagingTemplate.convertAndSendToUser(username, "/queue/messages", message);
            System.out.println("成功发送消息给用户: " + username + " -> /user/" + username + "/queue/messages");
        } catch (Exception e) {
            System.err.println("发送消息失败 - 用户: " + username + ", 错误: " + e.getMessage());
        }
    }

    private String generateAutoReply(String userMessage) {
        if (userMessage.contains("你好")) {
            return "你好！很高兴为你服务！";
        } else if (userMessage.contains("时间")) {
            return "当前时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        } else {
            return "已收到你的消息: " + userMessage;
        }
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}