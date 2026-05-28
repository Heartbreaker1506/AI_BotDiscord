//package bot;
//
//import music.MusicManager;
//import net.dv8tion.jda.api.EmbedBuilder;
//import net.dv8tion.jda.api.entities.Guild;
//import net.dv8tion.jda.api.entities.Member;
//import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
//import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
//import net.dv8tion.jda.api.hooks.ListenerAdapter;
//import net.dv8tion.jda.api.managers.AudioManager;
//
//import java.awt.Color;
//import java.time.Instant;
//
//public class MusicListener extends ListenerAdapter {
//
//    private static final Color MUSIC_COLOR = new Color(255, 100, 150);
//
//    @Override
//    public void onMessageReceived(MessageReceivedEvent event) {
//        if (event.getAuthor().isBot()) return;
//
//        String msg = event.getMessage().getContentRaw();
//        Guild guild = event.getGuild();
//        Member member = event.getMember();
//
//        if (member == null) return;
//
//        // ========== !play ==========
//        if (msg.toLowerCase().startsWith("!play ")) {
//            String url = msg.substring(6).trim();
//
//            if (member.getVoiceState() == null || member.getVoiceState().getChannel() == null) {
//                event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                        .setTitle("🎵 Lỗi")
//                        .setDescription("⚠️ Bạn phải ở trong voice channel để dùng lệnh này!")
//                        .setColor(Color.RED)
//                        .setTimestamp(Instant.now())
//                        .build()).queue();
//                return;
//            }
//
//            VoiceChannel channel = member.getVoiceState().getChannel().asVoiceChannel();
//
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("🎵 Đang tải nhạc...")
//                    .setDescription("🔗 URL: " + url)
//                    .setColor(MUSIC_COLOR)
//                    .setTimestamp(Instant.now())
//                    .build()).queue(loading -> {
//
//                MusicManager.loadAndPlay(guild, channel, url, () -> {
//                    loading.delete().queue();
//                    event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                            .setTitle("🎵 Đang phát")
//                            .setDescription("▶️ Đã thêm vào hàng chờ: " + url)
//                            .setColor(Color.GREEN)
//                            .setTimestamp(Instant.now())
//                            .build()).queue();
//                });
//            });
//        }
//
//        // ========== !pause ==========
//        else if (msg.equalsIgnoreCase("!pause")) {
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            musicManager.scheduler.pause();
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("⏸ Đã tạm dừng")
//                    .setDescription("Dùng `!resume` để tiếp tục")
//                    .setColor(MUSIC_COLOR)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//
//        // ========== !resume ==========
//        else if (msg.equalsIgnoreCase("!resume")) {
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            musicManager.scheduler.resume();
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("▶ Tiếp tục phát")
//                    .setDescription("Đã tiếp tục phát nhạc")
//                    .setColor(Color.GREEN)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//
//        // ========== !skip ==========
//        else if (msg.equalsIgnoreCase("!skip")) {
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            musicManager.scheduler.skip();
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("⏭ Đã bỏ qua")
//                    .setDescription("Chuyển sang bài tiếp theo trong hàng chờ")
//                    .setColor(MUSIC_COLOR)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//
//        // ========== !stop ==========
//        else if (msg.equalsIgnoreCase("!stop")) {
//            AudioManager audioManager = guild.getAudioManager();
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            musicManager.scheduler.stop();
//            audioManager.closeAudioConnection();
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("🛑 Đã dừng")
//                    .setDescription("Đã rời khỏi voice channel và xóa hàng chờ")
//                    .setColor(Color.RED)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//
//        // ========== !queue ==========
//        else if (msg.equalsIgnoreCase("!queue")) {
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            var queue = musicManager.scheduler.getQueue();
//            var current = musicManager.scheduler.getCurrentTrack();
//
//            if (current == null && queue.isEmpty()) {
//                event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                        .setTitle("📋 Hàng chờ")
//                        .setDescription("Không có bài hát nào trong hàng chờ!")
//                        .setColor(MUSIC_COLOR)
//                        .build()).queue();
//                return;
//            }
//
//            StringBuilder sb = new StringBuilder();
//            if (current != null) {
//                sb.append("**Đang phát:**\n");
//                sb.append("🎵 ").append(current.getInfo().title).append("\n\n");
//            }
//
//            if (!queue.isEmpty()) {
//                sb.append("**Hàng chờ:**\n");
//                int max = Math.min(10, queue.size());
//                for (int i = 0; i < max; i++) {
//                    sb.append(i+1).append(". ").append(queue.get(i).getInfo().title).append("\n");
//                }
//                if (queue.size() > 10) sb.append("... và ").append(queue.size() - 10).append(" bài khác");
//            }
//
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("📋 Danh sách phát")
//                    .setDescription(sb.toString())
//                    .setColor(MUSIC_COLOR)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//
//        // ========== !nowplaying ==========
//        else if (msg.equalsIgnoreCase("!np") || msg.equalsIgnoreCase("!nowplaying")) {
//            var musicManager = MusicManager.getGuildAudioPlayer(guild);
//            var current = musicManager.scheduler.getCurrentTrack();
//
//            if (current == null) {
//                event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                        .setDescription("🎵 Hiện không có bài hát nào đang phát")
//                        .setColor(MUSIC_COLOR)
//                        .build()).queue();
//                return;
//            }
//
//            event.getChannel().sendMessageEmbeds(new EmbedBuilder()
//                    .setTitle("🎵 Đang phát")
//                    .setDescription("**" + current.getInfo().title + "**")
//                    .addField("📺 Kênh", current.getInfo().author, true)
//                    .addField("⏱️ Thời lượng", formatDuration(current.getDuration()), true)
//                    .setUrl(current.getInfo().uri)
//                    .setColor(MUSIC_COLOR)
//                    .setTimestamp(Instant.now())
//                    .build()).queue();
//        }
//    }
//
//    private String formatDuration(long millis) {
//        long seconds = millis / 1000;
//        long minutes = seconds / 60;
//        seconds = seconds % 60;
//        long hours = minutes / 60;
//        minutes = minutes % 60;
//        if (hours > 0) return String.format("%d:%02d:%02d", hours, minutes, seconds);
//        return String.format("%d:%02d", minutes, seconds);
//    }
//}