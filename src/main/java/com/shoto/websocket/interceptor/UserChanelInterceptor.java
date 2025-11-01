package com.shoto.websocket.interceptor;

import com.sun.security.auth.UserPrincipal;
import io.micrometer.common.util.StringUtils;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import java.security.Principal;

public class UserChanelInterceptor implements ChannelInterceptor {

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // 关键：在连接时将用户身份与WebSocket会话关联，实际生产中我们应该使用有效登录token换取userId等用户唯一标识，而不是username
            String username = accessor.getFirstNativeHeader("username");
            if (StringUtils.isNotEmpty(username)) {
                Principal principal = new UserPrincipal(username); // 此处需要绑定用户身份，不然 convertAndSendToUser 无法送达
                accessor.setUser(principal);
                System.out.println("用户连接建立: " + principal.getName() + ", Session: " + accessor.getSessionId());
            }
        }
        if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            Principal principal = accessor.getUser();
            System.out.println("用户断开连接: " + principal.getName() + ", Session: " + accessor.getSessionId());
        }
        return message;
    }
}
