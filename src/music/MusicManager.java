//package music;
//
//import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
//import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
//import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
//import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
//import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
//import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
//import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
//import net.dv8tion.jda.api.entities.Guild;
//import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public class MusicManager {
//    private static final AudioPlayerManager playerManager = new DefaultAudioPlayerManager();
//    private static final Map<Long, GuildMusicManager> musicManagers = new HashMap<>();
//
//    static {
//        AudioSourceManagers.registerRemoteSources(playerManager);
//        AudioSourceManagers.registerLocalSource(playerManager);
//    }
//
//    public static synchronized GuildMusicManager getGuildAudioPlayer(Guild guild) {
//        long guildId = guild.getIdLong();
//        GuildMusicManager musicManager = musicManagers.get(guildId);
//
//        if (musicManager == null) {
//            musicManager = new GuildMusicManager(playerManager);
//            musicManagers.put(guildId, musicManager);
//        }
//
//        return musicManager;
//    }
//
//    public static void loadAndPlay(Guild guild, VoiceChannel channel, String trackUrl, Runnable onLoad) {
//        GuildMusicManager musicManager = getGuildAudioPlayer(guild);
//
//        guild.getAudioManager().openAudioConnection(channel);
//        guild.getAudioManager().setSendingHandler(musicManager.getSendHandler());
//
//        playerManager.loadItemOrdered(musicManager, trackUrl, new AudioLoadResultHandler() {
//            @Override
//            public void trackLoaded(AudioTrack track) {
//                musicManager.scheduler.queue(track);
//                if (onLoad != null) onLoad.run();
//            }
//
//            @Override
//            public void playlistLoaded(AudioPlaylist playlist) {
//                if (playlist.getTracks().isEmpty()) return;
//                for (AudioTrack track : playlist.getTracks()) {
//                    musicManager.scheduler.queue(track);
//                }
//                if (onLoad != null) onLoad.run();
//            }
//
//            @Override
//            public void noMatches() {
//                System.out.println("Không tìm thấy: " + trackUrl);
//            }
//
//            @Override
//            public void loadFailed(FriendlyException exception) {
//                System.out.println("Lỗi load track: " + exception.getMessage());
//            }
//        });
//    }
//}