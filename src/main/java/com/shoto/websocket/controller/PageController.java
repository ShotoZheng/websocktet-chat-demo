package com.shoto.websocket.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/user-chat")
    public String userChatPage() {
        return "user-chat";
    }
}
