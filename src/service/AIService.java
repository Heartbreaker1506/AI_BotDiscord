package service;

import util.HttpUtil;

public class AIService {

    private static final String SYSTEM_PROMPT =
            "Bạn là JARVIS - trợ lý AI thông minh, chuyên nghiệp và thân thiện. " +
                    "Phong cách trả lời: ngắn gọn, súc tích, dễ hiểu. " +
                    "Luôn trả lời bằng tiếng Việt trừ khi được yêu cầu khác. " +
                    "Đôi khi có thể dùng emoji cho sinh động. " +
                    "Không trả lời quá 500 từ.";

    public String chat(String prompt) {
        return HttpUtil.callAI(SYSTEM_PROMPT, prompt);
    }

    public String chat(String context, String prompt) {
        return HttpUtil.callAI(SYSTEM_PROMPT + "\n\n" + context, prompt);
    }
}