package util;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.concurrent.TimeUnit;

public class HttpUtil {

    private static final String GEMINI_API_KEY = "AIzaSyBcGN10MLUFSm1gPOfBBs83O7XmtjUO6JY";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    public static String callAI(String system, String user) {
        int maxRetry = 3;
        for (int i = 0; i < maxRetry; i++) {
            try {
                String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

                JSONObject json = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject content = new JSONObject();
                JSONArray parts = new JSONArray();

                parts.put(new JSONObject().put("text", system + "\n\nNgười dùng: " + user));
                content.put("parts", parts);
                contents.put(content);
                json.put("contents", contents);

                Request request = new Request.Builder()
                        .url(url)
                        .post(RequestBody.create(json.toString(), MediaType.get("application/json")))
                        .build();

                Response response = client.newCall(request).execute();
                String body = response.body().string();
                JSONObject obj = new JSONObject(body);

                if (obj.has("error")) {
                    String msg = obj.getJSONObject("error").getString("message");
                    if (msg.contains("high demand") || msg.contains("overloaded") || msg.contains("timeout")) {
                        System.out.println("⚠️ Server bận, thử lại lần " + (i + 1));
                        Thread.sleep(3000);
                        continue;
                    }
                    return "❌ Lỗi API: " + msg;
                }

                if (!obj.has("candidates") || obj.getJSONArray("candidates").length() == 0) {
                    return "⚠️ JARVIS không thể trả lời lúc này.";
                }

                return obj.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");

            } catch (Exception e) {
                System.out.println("❌ Lỗi lần " + (i+1) + ": " + e.getMessage());
                if (i == maxRetry - 1) return "❌ Lỗi kết nối: " + e.getMessage();
                try { Thread.sleep(2000); } catch (Exception ignored) {}
            }
        }
        return "⏳ JARVIS đang bận, thử lại sau nhé!";
    }
}