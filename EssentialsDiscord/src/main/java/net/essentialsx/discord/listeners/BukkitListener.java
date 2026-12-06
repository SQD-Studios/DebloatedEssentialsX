package net.essentialsx.discord.listeners;

import com.earth2me.essentials.Console;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.VersionUtil;
import net.ess3.api.IUser;
import net.ess3.api.events.AfkStatusChangeEvent;
import net.ess3.api.events.MuteStatusChangeEvent;
import net.ess3.api.events.PrivateMessageSentEvent;
import net.ess3.api.events.VanishStatusChangeEvent;
import net.ess3.provider.AbstractAchievementEvent;
import net.essentialsx.api.v2.events.AsyncUserDataLoadEvent;
import net.essentialsx.api.v2.events.UserActionEvent;
import net.essentialsx.api.v2.events.discord.DiscordMessageEvent;
import net.essentialsx.api.v2.services.discord.MessageType;
import net.essentialsx.discord.JDADiscordService;
import net.essentialsx.discord.util.DiscordUtil;
import net.essentialsx.discord.util.MessageUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.UUID;
import java.util.function.Supplier;

public class BukkitListener implements Listener {
    private final JDADiscordService jda;

    public BukkitListener(JDADiscordService jda) {
        this.jda = jda;
    }

    /**
     * Processes messages from all other events.
     * This way it allows other plugins to modify route/message or just cancel it.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDiscordMessage(DiscordMessageEvent event) {
        jda.sendMessage(event, event.getMessage(), event.isAllowGroupMentions());
    }

    // Bukkit Events

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPrivateMessage(PrivateMessageSentEvent event) {

        if (event.getSender() instanceof IUser && ((IUser) event.getSender()).isAuthorized("essentials.chat.spy.exempt")) {
            return;
        }

        sendDiscordMessage(MessageType.DefaultTypes.PRIVATE_CHAT,
                MessageUtil.formatMessage(jda.getSettings().getPmToDiscordFormat(),
                        MessageUtil.sanitizeDiscordMarkdown(event.getSender().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getSender().getDisplayName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getRecipient().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getRecipient().getDisplayName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getMessage())),
                event.getSender() instanceof IUser ? ((IUser) event.getSender()).getBase() : null);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMute(MuteStatusChangeEvent event) {
        if (!event.getValue()) {
            sendDiscordMessage(MessageType.DefaultTypes.MUTE,
                    MessageUtil.formatMessage(jda.getSettings().getUnmuteFormat(),
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getName()),
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getDisplayName())));
        } else if (event.getTimestamp().isPresent()) {
            final boolean console = event.getController() == null;
            final MessageFormat msg = event.getReason() == null ? jda.getSettings().getTempMuteFormat() : jda.getSettings().getTempMuteReasonFormat();
            sendDiscordMessage(MessageType.DefaultTypes.MUTE,
                    MessageUtil.formatMessage(msg,
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getName()),
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getDisplayName()),
                            MessageUtil.sanitizeDiscordMarkdown(console ? Console.NAME : event.getController().getName()),
                            MessageUtil.sanitizeDiscordMarkdown(console ? Console.displayName() : event.getController().getDisplayName()),
                            DateUtil.formatDateDiff(event.getTimestamp().get()),
                            MessageUtil.sanitizeDiscordMarkdown(event.getReason())));
        } else {
            final boolean console = event.getController() == null;
            final MessageFormat msg = event.getReason() == null ? jda.getSettings().getPermMuteFormat() : jda.getSettings().getPermMuteReasonFormat();
            sendDiscordMessage(MessageType.DefaultTypes.MUTE,
                    MessageUtil.formatMessage(msg,
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getName()),
                            MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getDisplayName()),
                            MessageUtil.sanitizeDiscordMarkdown(console ? Console.NAME : event.getController().getName()),
                            MessageUtil.sanitizeDiscordMarkdown(console ? Console.displayName() : event.getController().getDisplayName()),
                            MessageUtil.sanitizeDiscordMarkdown(event.getReason())));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(AsyncUserDataLoadEvent event) {
        // Delay join to let nickname load
        if (!isSilentJoinQuit(event.getUser(), "join") && !isVanishHide(event.getUser())) {
            // Check if this is the first time the player has joined
            if (event.isFirstJoin()) {
                sendJoinQuitMessage(event.getUser().getBase(), event.getJoinMessage(), MessageType.DefaultTypes.FIRST_JOIN);
            } else {
                sendJoinQuitMessage(event.getUser().getBase(), event.getJoinMessage(), MessageType.DefaultTypes.JOIN);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onQuit(PlayerQuitEvent event) {
        if (!isSilentJoinQuit(event.getPlayer(), "quit") && !isVanishHide(event.getPlayer())) {
            sendJoinQuitMessage(event.getPlayer(), getQuitMessage(event), MessageType.DefaultTypes.LEAVE);
        }
    }

    public boolean isSilentJoinQuit(final Player player, final String type) {
        return isSilentJoinQuit(jda.getPlugin().getEss().getUser(player), type);
    }

    public boolean isSilentJoinQuit(final IUser user, final String type) {
        return jda.getPlugin().getEss().getSettings().allowSilentJoinQuit() && user.isAuthorized("essentials.silent" + type);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVanishStatusChange(VanishStatusChangeEvent event) {
        // Note: getController() returns the vanished player due to a long-standing parameter swap in Commandvanish.
        final IUser vanished = event.getController();
        if (vanished == null || !jda.getSettings().isVanishFakeJoinLeave() || vanished.isLeavingHidden()) {
            return;
        }
        if (event.getValue()) {
            sendJoinQuitMessage(vanished.getBase(), yellowMessage(vanished.getName() + " left the game"), MessageType.DefaultTypes.LEAVE);
            return;
        }
        sendJoinQuitMessage(vanished.getBase(), yellowMessage(vanished.getName() + " joined the game"), MessageType.DefaultTypes.JOIN);
    }

    public void sendJoinQuitMessage(final Player player, final String message, MessageType type) {
        int onlineCount = jda.getPlugin().getEss().getOnlinePlayers().size();
        final MessageFormat format;
        switch (type.getKey()) {
            case "join":
                format = jda.getSettings().getJoinFormat(player);
                break;
            case "first-join":
                format = jda.getSettings().getFirstJoinFormat(player);
                break;
            default: // So that it will always be initialised. Other options shouldn't be possible.
                format = jda.getSettings().getQuitFormat(player);
                onlineCount = onlineCount - 1;
                break;

        }
        sendDiscordMessage(type,
                MessageUtil.formatMessage(format,
                        MessageUtil.sanitizeDiscordMarkdown(player.getName()),
                        MessageUtil.sanitizeDiscordMarkdown(playerDisplayName(player)),
                        MessageUtil.sanitizeDiscordMarkdown(message),
                        onlineCount,
                        jda.getPlugin().getEss().getUsers().getUserCount()),
                player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (isVanishHide(event.getEntity())) {
            return;
        }

        final World world = event.getEntity().getWorld();
        final Boolean showDeathMessages;
        showDeathMessages = world.getGameRuleValue(GameRules.SHOW_DEATH_MESSAGES);
        final String deathMessage = getDeathMessage(event);
        if ((showDeathMessages != null && !showDeathMessages) || deathMessage == null || deathMessage.trim().isEmpty()) {
            return;
        }

        sendDiscordMessage(MessageType.DefaultTypes.DEATH,
                MessageUtil.formatMessage(jda.getSettings().getDeathFormat(event.getEntity()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getEntity().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(playerDisplayName(event.getEntity())),
                        MessageUtil.sanitizeDiscordMarkdown(deathMessage)),
                event.getEntity());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAfk(AfkStatusChangeEvent event) {
        if (isVanishHide(event.getAffected())) {
            return;
        }

        final MessageFormat format;
        if (event.getValue()) {
            format = jda.getSettings().getAfkFormat(event.getAffected().getBase());
        } else {
            format = jda.getSettings().getUnAfkFormat(event.getAffected().getBase());
        }

        sendDiscordMessage(MessageType.DefaultTypes.AFK,
                MessageUtil.formatMessage(format,
                        MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getAffected().getDisplayName())),
                event.getAffected().getBase());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAdvancement(AbstractAchievementEvent event) {
        if (isVanishHide(event.getPlayer())) {
            return;
        }

        if (Boolean.FALSE.equals(getAdvancementMessagesRule(event.getPlayer().getWorld()))) {
            return;
        }

        sendDiscordMessage(MessageType.DefaultTypes.ADVANCEMENT,
                MessageUtil.formatMessage(jda.getSettings().getAdvancementFormat(event.getPlayer()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getPlayer().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(playerDisplayName(event.getPlayer())),
                        event.getName()),
                event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAction(UserActionEvent event) {
        if (isVanishHide(event.getUser())) {
            return;
        }

        sendDiscordMessage(MessageType.DefaultTypes.ACTION,
                MessageUtil.formatMessage(jda.getSettings().getActionFormat(event.getUser().getBase()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getUser().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(event.getUser().getDisplayName()),
                        event.getMessage()),
                event.getUser().getBase());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        if (isVanishHide(event.getPlayer())) {
            return;
        }
        sendDiscordMessage(MessageType.DefaultTypes.KICK,
                MessageUtil.formatMessage(jda.getSettings().getKickFormat(),
                        MessageUtil.sanitizeDiscordMarkdown(event.getPlayer().getName()),
                        MessageUtil.sanitizeDiscordMarkdown(playerDisplayName(event.getPlayer())),
                        MessageUtil.sanitizeDiscordMarkdown(getKickReason(event))));
    }

    private boolean isVanishHide(final Player player) {
        return isVanishHide(jda.getPlugin().getEss().getUser(player));
    }

    private boolean isVanishHide(final IUser user) {
        return jda.getSettings().isVanishHideMessages() && (user.isHidden() || user.isLeavingHidden());
    }

    private void sendDiscordMessage(final MessageType messageType, final String message) {
        sendDiscordMessage(messageType, message, null);
    }

    private void sendDiscordMessage(final MessageType messageType, final String message, final Player player) {
        String avatarUrl = null;
        String name = null;
        UUID uuid = null;
        if (player != null) {
            if (jda.getSettings().isShowAvatar()) {
                avatarUrl = DiscordUtil.getAvatarUrl(jda, player);
            }

            name = MessageUtil.formatMessage(jda.getSettings().getMcToDiscordNameFormat(player),
                    player.getName(),
                    playerDisplayName(player),
                    jda.getPlugin().getEss().getSettings().getWorldAlias(player.getWorld().getName()),
                    FormatUtil.stripEssentialsFormat(jda.getPlugin().getEss().getPermissionsHandler().getPrefix(player)),
                    FormatUtil.stripEssentialsFormat(jda.getPlugin().getEss().getPermissionsHandler().getSuffix(player)),
                    jda.getGuild().getMember(jda.getJda().getSelfUser()).getEffectiveName());

            uuid = player.getUniqueId();
        }

        DiscordUtil.dispatchDiscordMessage(jda, messageType, message, false, avatarUrl, name, uuid);
    }

    private static String playerDisplayName(final Player player) {
        return componentMessageOrFallback(player, Player.class, "displayName", () -> oldPlayerDisplayName(player));
    }

    private static String getQuitMessage(final PlayerQuitEvent event) {
        return componentMessageOrFallback(event, PlayerQuitEvent.class, "quitMessage", () -> oldQuitMessage(event));
    }

    private static String getDeathMessage(final PlayerDeathEvent event) {
        return componentMessageOrFallback(event, PlayerDeathEvent.class, "deathMessage", () -> oldDeathMessage(event));
    }

    private static String getKickReason(final PlayerKickEvent event) {
        return componentMessageOrFallback(event, PlayerKickEvent.class, "reason", () -> oldKickReason(event));
    }

    private static String componentMessageOrFallback(final Object source, final Class<?> sourceClass, final String methodName, final Supplier<String> fallback) {
        try {
            final Method method = sourceClass.getMethod(methodName);
            final Object component = method.invoke(source);
            return component == null ? null : legacyText((Component) component);
        } catch (final NoSuchMethodException ignored) {
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to read component message " + methodName, e);
        }
        return fallback.get();
    }

    private static String oldPlayerDisplayName(final Player player) {
        //noinspection deprecation
        return player.getDisplayName();
    }

    private static String oldQuitMessage(final PlayerQuitEvent event) {
        //noinspection deprecation
        return event.getQuitMessage();
    }

    private static String oldDeathMessage(final PlayerDeathEvent event) {
        //noinspection deprecation
        return event.getDeathMessage();
    }

    private static String oldKickReason(final PlayerKickEvent event) {
        //noinspection deprecation
        return event.getReason();
    }

    private static String legacyText(final Component component) {
        return component == null ? null : LegacyComponentSerializer.legacySection().serialize(component);
    }

    private static String yellowMessage(final String message) {
        return LegacyComponentSerializer.legacySection().serialize(Component.text(message, NamedTextColor.YELLOW));
    }

    private static Boolean getAdvancementMessagesRule(final World world) {
        return world.getGameRuleValue(GameRules.SHOW_ADVANCEMENT_MESSAGES);
    }

}
