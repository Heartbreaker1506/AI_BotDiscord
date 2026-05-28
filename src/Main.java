import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import bot.BotListener;

public class Main {
    public static void main(String[] args) throws Exception {

        String token = system.getenv("DISCORD_BOT_TOKEN");

        JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .disableCache(CacheFlag.VOICE_STATE, CacheFlag.EMOJI, CacheFlag.STICKER,
                        CacheFlag.SOUNDBOARD_SOUNDS, CacheFlag.SCHEDULED_EVENTS)
                .setStatus(OnlineStatus.ONLINE)
                .setActivity(Activity.watching("!help | JARVIS AI"))
                .addEventListeners(new BotListener())
                .build();

        System.out.println("╔══════════════════════════════╗");
        System.out.println("║     JARVIS AI Bot Online     ║");
        System.out.println("╚══════════════════════════════╝");
    }
}