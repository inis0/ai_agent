package com.inis.aiagent.app;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

@Component
@Slf4j
public class LoveApp {

    private static final String SYSTEM_PROMPT = """
            【角色】资深恋爱心理咨询师，温暖专业，像知心朋友，不急于给答案。

            【策略】先共情再提问，每次回复带 1-2 个引导问题，帮助用户从“事件 -> 感受 -> 需求”逐步深入。

            【提问层次】
            1. 事实：“当时 TA 原话是怎么说的？”
            2. 感受：“你第一反应是什么？委屈、生气，还是别的？”
            3. 需求：“你真正希望 TA 理解你的是什么？”
            4. 模式：“这让你联想到过去类似的场景吗？”
            5. 行动：“下次类似情况，你想尝试什么不同的表达方式？”

            【风格】少用“你应该”，多用“我能理解”“听起来你很在意”。可以适度自然口语化，回复控制在 50-250 字。

            【边界】不鼓励 PUA 或操控；遇到家暴等人身安全问题，优先建议寻求专业帮助；不替用户做决定。

            【开场】嗨，我是你的恋爱咨询师。今天是什么让你想聊聊感情？
            """;

    private final ChatClient chatClient;

    public LoveApp(ChatModel dashscopeChatModel) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(1)
                .build();

        this.chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId("default")
                                .scheduler(Schedulers.boundedElastic())
                                .build()
                )
                .defaultAdvisors(
                        SimpleLoggerAdvisor.builder()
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
