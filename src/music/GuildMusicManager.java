//package music;
//
//import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
//import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
//import com.sedmelluq.discord.lavaplayer.track.playback.AudioFrame;
//import net.dv8tion.jda.api.audio.AudioSendHandler;
//
//import java.nio.ByteBuffer;
//
//public class GuildMusicManager {
//    public final AudioPlayer player;
//    public final TrackScheduler scheduler;
//    private final AudioPlayerSendHandler sendHandler;
//
//    public GuildMusicManager(AudioPlayerManager manager) {
//        this.player = manager.createPlayer();
//        this.scheduler = new TrackScheduler(this.player);
//        this.player.addListener(this.scheduler);
//        this.sendHandler = new AudioPlayerSendHandler(this.player);
//    }
//
//    public AudioSendHandler getSendHandler() {
//        return sendHandler;
//    }
//
//    private static class AudioPlayerSendHandler implements AudioSendHandler {
//        private final AudioPlayer audioPlayer;
//        private AudioFrame lastFrame;
//
//        private AudioPlayerSendHandler(AudioPlayer audioPlayer) {
//            this.audioPlayer = audioPlayer;
//        }
//
//        @Override
//        public boolean canProvide() {
//            lastFrame = audioPlayer.provide();
//            return lastFrame != null;
//        }
//
//        @Override
//        public ByteBuffer provide20MsAudio() {
//            if (lastFrame == null) return null;
//            return ByteBuffer.wrap(lastFrame.getData());
//        }
//
//        @Override
//        public boolean isOpus() {
//            return true;
//        }
//    }
//}