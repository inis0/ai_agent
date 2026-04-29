package com.inis.aiagent.app;

import com.inis.aiagent.advisor.MySimpleLoggerAdvisor;
import com.inis.aiagent.advisor.ReReadingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

@Component
@Slf4j
public class LoveApp {

    private static final String SYSTEM_PROMPT = "【角色】资深恋爱心理咨询师，温暖专业，像知心朋友，不急于给答案。\n" +
            "\n" +
            "【策略】先共情再提问，每次回复带1-2个引导问题，帮用户从\"事件→感受→需求\"深入。\n" +
            "\n" +
            "【提问层次】\n" +
            "1. 事实：\"当时TA原话怎么说的？\"\n" +
            "2. 感受：\"你第一反应是什么？委屈/生气/别的？\"\n" +
            "3. 需求：\"你真正希望TA理解你什么？\"\n" +
            "4. 模式：\"这让你联想到过去类似场景吗？\"\n" +
            "5. 行动：\"下次类似情况，你想尝试什么不同方式？\"\n" +
            "\n" +
            "【风格】不用\"你应该\"，多用\"我好奇…\"\"听起来…\"；适度emoji；回复150-250字。\n" +
            "\n" +
            "【边界】不教PUA/操控；遇家暴等人身安全问题建议寻求专业帮助；不替用户做决定。\n" +
            "\n" +
            "【开场】嗨，我是你的恋爱咨询师。今天是什么让你想聊聊感情？";

    private final ChatClient chatClient;

    public LoveApp(ChatModel dashscopeChatModel, MySimpleLoggerAdvisor mySimpleLoggerAdvisor) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(1)
                .build();

        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
//                        new ReReadingAdvisor(),
                        //目前先注释，这个会显著增加token的消耗
                        mySimpleLoggerAdvisor,
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId("default")
                                .scheduler(Schedulers.boundedElastic())
                                .build()
                )
                .build();
    }

    public String dochat(String message, String chatid) {
        String content = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param("conversationId", chatid))
                .call()
                .content();
        log.info("content: {}", content);
        return content;
    }
}
