package com.inis.aiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
//http 方式调用
public class HttpAiInvoke {
    public static void main(String[] args) {
        // 1. 你的 API-KEY（替换成自己的真实密钥）
        String apiKey = TextApiKey.API_KEY;

        // 2. 请求地址
        String url = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

        // 3. 构建请求体 JSON（和 curl 里的 data 完全一致）
        JSONObject body = JSONUtil.createObj();
        // 模型
        body.set("model", "qwen-plus");

        // input 部分
        JSONObject input = JSONUtil.createObj();
        // 消息数组
        input.set("messages", JSONUtil.createArray()
                .put(JSONUtil.createObj().set("role", "system").set("content", "You are a helpful assistant."))
                .put(JSONUtil.createObj().set("role", "user").set("content", "你是谁？"))
        );
        body.set("input", input);

        // parameters 部分
        JSONObject parameters = JSONUtil.createObj();
        parameters.set("result_format", "message");
        body.set("parameters", parameters);

        // 4. 发送 POST 请求（Hutool 核心代码）
        try (HttpResponse response = HttpRequest.post(url)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body.toString())  // 直接传入 JSON 字符串
                .execute()) {

            // 5. 获取响应结果
            System.out.println("响应状态码：" + response.getStatus());
            System.out.println("响应内容：" + response.body());
        }
    }
}
