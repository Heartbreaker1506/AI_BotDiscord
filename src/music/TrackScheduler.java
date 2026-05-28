//package music;
//
//import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
//import com.sedmelluq.discord.lavaplayer.player.event.AudioEventAdapter;
//import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
//import com.sedmelluq.discord.lavaplayer.track.AudioTrackEndReason;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class TrackScheduler extends AudioEventAdapter {
//    private final AudioPlayer player;
//    private final List<AudioTrack> queue = new ArrayList<>();
//
//    public TrackScheduler(AudioPlayer player) {
//        this.player = player;
//    }
//
//    public void queue(AudioTrack track) {
//        if (!player.startTrack(track, true)) {
//            queue.add(track);
//        }
//    }
//
//    public void nextTrack() {
//        if (!queue.isEmpty()) {
//            player.startTrack(queue.remove(0), false);
//        } else {
//            player.stopTrack();
//        }
//    }
//
//    public void skip() {
//        nextTrack();
//    }
//
//    public void pause() {
//        player.setPaused(true);
//    }
//
//    public void resume() {
//        player.setPaused(false);
//    }
//
//    public void stop() {
//        player.stopTrack();
//        queue.clear();
//    }
//
//    public List<AudioTrack> getQueue() {
//        return new ArrayList<>(queue);
//    }
//
//    public AudioTrack getCurrentTrack() {
//        return player.getPlayingTrack();
//    }
//
//    @Override
//    public void onTrackEnd(AudioPlayer player, AudioTrack track, AudioTrackEndReason endReason) {
//        if (endReason.mayStartNext) {
//            nextTrack();
//        }
//    }
//}