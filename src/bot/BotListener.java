package bot;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import service.AIService;

import java.awt.Color;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class BotListener extends ListenerAdapter {

    private final AIService aiService = new AIService();

    private static final Color BLUE   = new Color(0, 180, 255);
    private static final Color GREEN  = new Color(0, 220, 120);
    private static final Color RED    = new Color(255, 70, 70);
    private static final Color YELLOW = new Color(255, 200, 0);
    private static final Color PURPLE = new Color(160, 100, 255);

    private final Map<String, StringBuilder> chatHistory = new HashMap<>();

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String msg = event.getMessage().getContentRaw().trim();
        String userId = event.getAuthor().getId();
        User user = event.getAuthor();

        // ========== !help ==========
        if (msg.equalsIgnoreCase("!help")) {
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("🤖 J.A.R.V.I.S — Trung Tâm Đầu Não")
                    .setDescription("**NGƯỜI ĐIỀU HÀNH: Nguyễn Minh Quân**\n Xin chào! Tôi là **JARVIS** — trợ lý AI của bạn.\nDưới đây là danh sách các lệnh có sẵn:")
                    .addField("🤖 AI & Chat", "`!ask [câu hỏi]` — Hỏi JARVIS bất cứ điều gì\n`!chat [tin nhắn]` — Chat có nhớ ngữ cảnh\n`!reset` — Xóa lịch sử hội thoại", false)
                    .addField("🎲 Tiện Ích", "`!ping` — Kiểm tra độ trễ\n`!roll [số]` — Tung xúc xắc\n`!flip` — Tung đồng xu\n`!calc [phép tính]` — Máy tính", false)
                    .addField("🎵 Nhạc", "Đang Cập Nhật từ từ mọi người ơi", false)
//                  .addField("🎵 Nhạc", "`Đang Cập Nhật từ từ mọi người ơi`\n`!play <url>` — Phát nhạc từ YouTube\n`!pause` — Tạm dừng\n`!resume` — Tiếp tục\n`!skip` — Bỏ qua bài hiện tại\n`!stop` — Dừng và rời voice\n`!queue` — Xem danh sách chờ\n`!np` — Bài đang phát", false)
                    .addField("ℹ️ Thông Tin", "`!info` — Thông tin về JARVIS\n`!server` — Thông tin server\n`!user` — Thông tin cá nhân\n`!help` — Hiển thị menu này", false)
                    .addField("Donate ủng hộ có thêm chức năng mới hoặc dự án mới sẽ báo ngay", "`MOMO` — 0395177843\n`Sacombank` — 070119938838", false)
                    .setColor(BLUE)
                    .setThumbnail(event.getJDA().getSelfUser().getEffectiveAvatarUrl())
                    .setFooter("JARVIS AI System • Prefix: !", event.getJDA().getSelfUser().getEffectiveAvatarUrl())
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !ping ==========
        else if (msg.equalsIgnoreCase("!ping")) {
            final long start = System.currentTimeMillis();
            event.getChannel().sendMessage("📡 Đang đo...").queue(m -> {
                long ping = System.currentTimeMillis() - start;
                long gatewayPing = event.getJDA().getGatewayPing();
                String status = ping < 100 ? "🟢 Xuất sắc" : ping < 200 ? "🟡 Tốt" : "🔴 Chậm";
                EmbedBuilder embed = new EmbedBuilder()
                        .setTitle("📡 JARVIS — Kiểm Tra Kết Nối")
                        .addField("Độ Trễ Bot", ping + " ms", true)
                        .addField("Độ Trễ Gateway", gatewayPing + " ms", true)
                        .addField("Trạng Thái", status, true)
                        .setColor(ping < 200 ? GREEN : RED)
                        .setTimestamp(Instant.now());
                m.delete().queue();
                event.getChannel().sendMessageEmbeds(embed.build()).queue();
            });
        }

        // ========== !ask ==========
        else if (msg.toLowerCase().startsWith("!ask ")) {
            final String input = msg.substring(5).trim();
            if (input.isEmpty()) {
                event.getChannel().sendMessage("⚠️ Vui lòng nhập câu hỏi! Ví dụ: `!ask trái đất hình gì?`").queue();
                return;
            }
            event.getChannel().sendMessage("⚙️ **JARVIS đang xử lý...**").queue(loading -> {
                String reply = aiService.chat(input);
                EmbedBuilder embed = new EmbedBuilder()
                        .setTitle("🤖 JARVIS")
                        .addField("❓ Câu hỏi", input, false)
                        .addField("💬 Trả lời", reply.length() > 1024 ? reply.substring(0, 1020) + "..." : reply, false)
                        .setColor(BLUE)
                        .setFooter("Hỏi bởi " + user.getName(), user.getEffectiveAvatarUrl())
                        .setTimestamp(Instant.now());
                loading.delete().queue();
                event.getChannel().sendMessageEmbeds(embed.build()).queue();
            });
        }

        // ========== !chat ==========
        else if (msg.toLowerCase().startsWith("!chat ")) {
            final String input = msg.substring(6).trim();
            if (input.isEmpty()) {
                event.getChannel().sendMessage("⚠️ Vui lòng nhập tin nhắn! Ví dụ: `!chat xin chào`").queue();
                return;
            }
            chatHistory.putIfAbsent(userId, new StringBuilder());
            final StringBuilder history = chatHistory.get(userId);
            history.append("Người dùng: ").append(input).append("\n");

            event.getChannel().sendMessage("💭 **JARVIS đang suy nghĩ...**").queue(loading -> {
                String context = "Đây là lịch sử hội thoại:\n" + history.toString();
                String reply = aiService.chat(context, input);
                history.append("JARVIS: ").append(reply).append("\n");

                String[] lines = history.toString().split("\n");
                if (lines.length > 20) {
                    history.setLength(0);
                    for (int i = lines.length - 20; i < lines.length; i++) {
                        history.append(lines[i]).append("\n");
                    }
                }

                EmbedBuilder embed = new EmbedBuilder()
                        .setTitle("💬 JARVIS Chat")
                        .setDescription(reply.length() > 2048 ? reply.substring(0, 2044) + "..." : reply)
                        .setColor(PURPLE)
                        .setFooter(user.getName() + " • Dùng !reset để xóa lịch sử", user.getEffectiveAvatarUrl())
                        .setTimestamp(Instant.now());
                loading.delete().queue();
                event.getChannel().sendMessageEmbeds(embed.build()).queue();
            });
        }

        // ========== !reset ==========
        else if (msg.equalsIgnoreCase("!reset")) {
            chatHistory.remove(userId);
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("🔄 Đã Xóa Lịch Sử")
                    .setDescription("Lịch sử hội thoại của bạn đã được xóa. Bắt đầu cuộc trò chuyện mới thôi!")
                    .setColor(GREEN)
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !roll ==========
        else if (msg.toLowerCase().startsWith("!roll")) {
            int parsedMax;
            try {
                String[] parts = msg.split(" ");
                parsedMax = (parts.length > 1) ? Integer.parseInt(parts[1]) : 6;
                if (parsedMax < 2) parsedMax = 6;
            } catch (Exception ignored) {
                parsedMax = 6;
            }
            final int max = parsedMax;
            final int result = (int)(Math.random() * max) + 1;
            final String emoji = result == max ? "🎯" : result == 1 ? "💀" : "🎲";

            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle(emoji + " Tung Xúc Xắc")
                    .setDescription(user.getAsMention() + " tung **1d" + max + "** và ra được...")
                    .addField("Kết Quả", "**" + result + "** / " + max, false)
                    .setColor(result == max ? GREEN : YELLOW)
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !flip ==========
        else if (msg.equalsIgnoreCase("!flip")) {
            boolean heads = Math.random() > 0.5;
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("🪙 Tung Đồng Xu")
                    .setDescription(user.getAsMention() + " tung đồng xu và ra được...")
                    .addField("Kết Quả", heads ? "**🌕 Ngửa**" : "**🌑 Sấp**", false)
                    .setColor(YELLOW)
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !calc ==========
        else if (msg.toLowerCase().startsWith("!calc ")) {
            final String expr = msg.substring(6).trim();
            try {
                double result = eval(expr);
                String resultStr = result == (long) result ? String.valueOf((long) result) : String.valueOf(result);
                EmbedBuilder embed = new EmbedBuilder()
                        .setTitle("🧮 Máy Tính JARVIS")
                        .addField("Biểu Thức", "`" + expr + "`", false)
                        .addField("Kết Quả", "**" + resultStr + "**", false)
                        .setColor(GREEN)
                        .setTimestamp(Instant.now());
                event.getChannel().sendMessageEmbeds(embed.build()).queue();
            } catch (Exception e) {
                event.getChannel().sendMessage("❌ Biểu thức không hợp lệ! Ví dụ: `!calc 2 + 2 * 5`").queue();
            }
        }

        // ========== !info ==========
        else if (msg.equalsIgnoreCase("!info")) {
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("ℹ️ Thông Tin JARVIS")
                    .setDescription("**J**ust **A** **R**ather **V**ery **I**ntelligent **S**ystem")
                    .addField("🤖 Phiên Bản", "JARVIS v1.0", true)
                    .addField("⚡ Ngôn Ngữ", "Java + JDA", true)
                    .addField("🧠 AI Engine", "Gemini 2.5 Flash", true)
                    .addField("👨‍💻 Developer","Nguyễn Minh Quân" , true)
                    .addField("📊 Số Server", String.valueOf(event.getJDA().getGuilds().size()), true)
                    .addField("👥 Số User", String.valueOf(event.getJDA().getUsers().size()), true)
                    .setThumbnail(event.getJDA().getSelfUser().getEffectiveAvatarUrl())
                    .setColor(BLUE)
                    .setFooter("JARVIS AI System")
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !server ==========
        else if (msg.equalsIgnoreCase("!server")) {
            var guild = event.getGuild();
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("🏠 Thông Tin Server")
                    .addField("📛 Tên", guild.getName(), true)
                    .addField("👑 Owner", guild.getOwner().getAsMention(), true)
                    .addField("👥 Thành Viên", String.valueOf(guild.getMemberCount()), true)
                    .addField("💬 Kênh Text", String.valueOf(guild.getTextChannels().size()), true)
                    .addField("🔊 Kênh Voice", String.valueOf(guild.getVoiceChannels().size()), true)
                    .addField("🎭 Vai Trò", String.valueOf(guild.getRoles().size()), true)
                    .addField("📅 Ngày Tạo", guild.getTimeCreated().toString().substring(0, 10), true)
                    .setThumbnail(guild.getIconUrl())
                    .setColor(BLUE)
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }

        // ========== !user ==========
        else if (msg.equalsIgnoreCase("!user")) {
            var member = event.getMember();
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("👤 Thông Tin Người Dùng")
                    .addField("📛 Tên", user.getName(), true)
                    .addField("🆔 ID", user.getId(), true)
                    .addField("🎭 Vai Trò Cao Nhất", member.getRoles().isEmpty() ? "Không có" : member.getRoles().get(0).getName(), true)
                    .addField("📅 Tham Gia Server", member.getTimeJoined().toString().substring(0, 10), true)
                    .addField("📅 Tạo Tài Khoản", user.getTimeCreated().toString().substring(0, 10), true)
                    .addField("🤖 Là Bot?", user.isBot() ? "Có" : "Không", true)
                    .setThumbnail(user.getEffectiveAvatarUrl())
                    .setColor(PURPLE)
                    .setTimestamp(Instant.now());
            event.getChannel().sendMessageEmbeds(embed.build()).queue();
        }
    }

    // Hàm tính toán
    private double eval(String exprInput) {
        final String expr = exprInput.replaceAll("\\s+", "");
        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < expr.length()) ? expr.charAt(pos) : -1; }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }
            double parse() { nextChar(); double x = parseExpr(); if (pos < expr.length()) throw new RuntimeException(); return x; }
            double parseExpr() {
                double x = parseTerm();
                while (true) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                while (true) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) { x = parseExpr(); eat(')'); }
                else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(expr.substring(startPos, this.pos));
                } else throw new RuntimeException();
                return x;
            }
        }.parse();
    }
}