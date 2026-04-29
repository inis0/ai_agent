package com.inis.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class LoveAppTest {
@Resource
private LoveApp loveApp;
    @Test
    void testchat() {
        String chatid = UUID.randomUUID().toString();
        //1
        String message ="你好，我是鲁迪";
        String answer =loveApp.dochat(message,chatid);
        //2
        message ="我想让我的另一半（柒戚）更爱我";
        answer =loveApp.dochat(message,chatid);
        Assertions.assertNotNull(answer);
        //3
        message ="我的另一半叫什么，你还记得吗？她名字好听吗？";
        answer =loveApp.dochat(message,chatid);
        Assertions.assertNotNull(answer);
    }
}
