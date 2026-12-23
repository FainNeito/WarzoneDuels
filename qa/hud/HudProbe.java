import java.util.*;
import java.lang.reflect.Proxy;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.text.TextComponent;
import dev.minecraft.warzoneduels.adapter.bukkit.hud.DuelHud;
public class HudProbe extends JavaPlugin {
    static class Client {
        final List<String> frames = new ArrayList<>();
        final List<Integer> frameTicks = new ArrayList<>();
        final List<String> sounds = new ArrayList<>();
        final List<Integer> soundTicks = new ArrayList<>();
        final UUID id = UUID.randomUUID();
        boolean dead;
        final Player player;
        Client(boolean pack) {
            player=(Player)Proxy.newProxyInstance(Player.class.getClassLoader(),new Class[]{Player.class},(p,m,a)->{
                return switch(m.getName()) {
                    case "getUniqueId" -> id;
                    case "isOnline" -> true;
                    case "isDead" -> dead;
                    case "hasResourcePack" -> pack;
                    case "playSound" -> {
                        var sound=(Sound)a[0];
                        if(Registry.SOUNDS.get(NamespacedKey.fromString(sound.name().asString()))==null) throw new AssertionError("unknown sound "+sound.name());
                        sounds.add(sound.name().value()); soundTicks.add(Bukkit.getCurrentTick());
                        yield null;
                    }
                    case "showTitle" -> {
                        var title=(TextComponent)((Title)a[0]).title();
                        frames.add(title.content()); frameTicks.add(Bukkit.getCurrentTick());
                        if(title.content().charAt(0)>=0xe100 && !"warzoneduels:duel_hud".equals(title.font().asString())) throw new AssertionError("font");
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(m.toString());
                };
            });
        }
        void verify(int row,int length,int soundCount) {
            var expected=new ArrayList<String>();
            for(int i=0;i<16;i++)expected.add(Character.toString(0xe100+16*row+i));
            check(expected.equals(frames),"row "+row+" frames="+frames.size());
            check(frameTicks.getLast()-frameTicks.getFirst()==length,"row "+row+" ticks="+frameTicks);
            check(sounds.size()==soundCount,"row "+row+" sounds="+sounds);
            check(soundTicks.getFirst().equals(frameTicks.getFirst()),"row "+row+" sound start");
        }
    }
    static void check(boolean ok,String message) { if(!ok)throw new AssertionError(message); }
    public void onEnable() {
        var plugin=(JavaPlugin)Bukkit.getPluginManager().getPlugin("WarzoneDuels");
        check(plugin.isEnabled(),"WarzoneDuels did not enable");
        var hud=new DuelHud(plugin);
        Bukkit.getScheduler().runTask(this,()->{
            try {
                var counts=new ArrayList<Client>();
                for(int n=1;n<=5;n++) { var c=new Client(true); hud.countdown(c.player,n,"3v3","Desert"); counts.add(c); }
                var early=new Client(true); hud.countdown(early.player,8,"1v1","Desert");
                var start=new Client(true); hud.fight(start.player);
                var loss=new Client(true); loss.dead=true; hud.result(loss.player,false,true);
                check(loss.frames.isEmpty() && loss.sounds.isEmpty(),"premature defeat");
                loss.dead=false; hud.respawn(loss.player);
                var win=new Client(true); hud.result(win.player,true,true);
                var plain=new Client(false); hud.result(plain.player,false,false);
                var cancelled=new Client(true); hud.fight(cancelled.player); hud.stop(cancelled.id);
                var replaced=new Client(true); hud.countdown(replaced.player,1,"1v1","Desert"); hud.fight(replaced.player);
                Bukkit.getScheduler().runTaskLater(this,()->{
                    try {
                        int[] countSounds={6,4,3,3,3};
                        for(int n=1;n<=5;n++) counts.get(n-1).verify(n-1,18,countSounds[n-1]);
                        check(early.frames.equals(List.of("8")) && early.sounds.size()==1,"long countdown");
                        start.verify(5,19,7); loss.verify(6,30,12); win.verify(7,30,12); replaced.verify(5,19,7);
                        check(plain.frames.equals(List.of("DEFEAT")) && plain.sounds.equals(loss.sounds),"native fallback");
                        check(cancelled.frames.isEmpty() && cancelled.sounds.isEmpty(),"cancellation");
                        getLogger().info("PASS sixteen-frame cues, sound timelines, no-pack fallback, cancellation, replacement, respawn");
                    } catch(Throwable t) {t.printStackTrace();} finally {hud.close();Bukkit.shutdown();}
                },45);
            } catch(Throwable t) {t.printStackTrace();Bukkit.shutdown();}
        });
    }
}
