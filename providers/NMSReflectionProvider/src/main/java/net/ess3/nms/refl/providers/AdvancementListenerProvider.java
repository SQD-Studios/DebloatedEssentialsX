package net.ess3.nms.refl.providers;

import net.ess3.provider.AbstractAchievementEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

public class AdvancementListenerProvider implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAdvancement(final PlayerAdvancementDoneEvent event) {
        try {
            final String key = "advancements." + event.getAdvancement().getKey().getKey().replace('/', '.') + ".title";
            final String translation = PlainTextComponentSerializer.builder().build().serialize(event.getAdvancement().displayName());
            if (!key.equals(translation)) {
                Bukkit.getPluginManager().callEvent(new AbstractAchievementEvent(event.getPlayer(), translation));
            }
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
    }
}
