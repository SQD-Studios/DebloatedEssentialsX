package net.ess3.provider.providers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class PaperCommandSender extends BukkitSenderProvider {
    private static final boolean FORWARDING_SENDER_AVAILABLE;

    static {
        boolean jmpHappy;
        try {
            Bukkit.createCommandSender(_ -> {
            });
            jmpHappy = true;
        } catch (NoSuchMethodError ignored) {
            jmpHappy = false;
        }
        FORWARDING_SENDER_AVAILABLE = jmpHappy;
    }

    public PaperCommandSender(ConsoleCommandSender base, MessageHook hook) {
        super(base, hook);
    }

    public static boolean forwardingSenderAvailable() {
        return FORWARDING_SENDER_AVAILABLE;
    }

    public static CommandSender createCommandSender(Consumer<String> consumer) {
        if (!forwardingSenderAvailable()) {
            return null;
        }
        return Bukkit.createCommandSender(component -> consumer.accept(LegacyComponentSerializer.legacySection().serialize(component)));
    }

    @Override
    public void sendMessage(ComponentLike message) {
        sendDumbComponent(message.asComponent());
    }

    @Override
    public void sendMessage(@NotNull Component message) {
        sendDumbComponent(message);
    }

    public void sendDumbComponent(Component message) {
        sendMessage(LegacyComponentSerializer.legacySection().serialize(message));
    }

    @Override
    public @NotNull Component name() {
        return base.name();
    }
}
