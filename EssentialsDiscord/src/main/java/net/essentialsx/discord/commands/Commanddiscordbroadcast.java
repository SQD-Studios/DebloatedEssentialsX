package net.essentialsx.discord.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.CommandSource;
import com.vdurmont.emoji.EmojiParser;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji;
import net.ess3.api.TranslatableException;
import net.essentialsx.discord.EssentialsDiscord;
import net.essentialsx.discord.JDADiscordService;
import net.essentialsx.discord.util.DiscordUtil;
import net.essentialsx.discord.util.MessageUtil;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;

@Command("discordbroadcast")
@Aliases({"dbroadcast", "dbc", "dbcast", "ediscordbroadcast", "edbroadcast", "edbc", "edbcast"})
@Permission("essentials.discordbroadcast")
public class Commanddiscordbroadcast {
    private final EssentialsDiscord plugin;

    public Commanddiscordbroadcast(final EssentialsDiscord plugin) {
        this.plugin = plugin;
    }

    @Executes
    void run(final CommandSender sender, @DiscordChannelSuggestion final String channelName, @DiscordEmoteSuggestion @StringArg(GREEDY) final String message) {
        final CommandSource source = new CommandSource((Essentials) plugin.getEss(), sender);
        if (!source.isAuthorized("essentials.discordbroadcast." + channelName)) {
            plugin.getEss().showError(source, new TranslatableException("discordbroadcastPermission", channelName), "discordbroadcast");
            return;
        }

        String finalMessage = message;
        if (!source.isAuthorized("essentials.discordbroadcast.markdown")) {
            finalMessage = MessageUtil.sanitizeDiscordMarkdown(finalMessage);
        }

        final JDADiscordService jda = (JDADiscordService) plugin.getJda();
        final TextChannel channel = jda.getDefinedChannel(channelName, false);
        if (channel == null) {
            plugin.getEss().showError(source, new TranslatableException("discordbroadcastInvalidChannel", channelName), "discordbroadcast");
            return;
        }

        if (!channel.canTalk()) {
            plugin.getEss().showError(source, new TranslatableException("discordNoSendPermission", channel.getName()), "discordbroadcast");
            return;
        }

        channel.sendMessage(jda.parseMessageEmotes(finalMessage))
                .setAllowedMentions(source.isAuthorized("essentials.discordbroadcast.ping") ? null : DiscordUtil.NO_GROUP_MENTIONS)
                .queue();

        source.sendTl("discordbroadcastSent", "#" + EmojiParser.parseToAliases(channel.getName()));
    }

    @CustomSuggestion
    public @interface DiscordChannelSuggestion {
    }

    @CustomSuggestion
    public @interface DiscordEmoteSuggestion {
    }

    @DiscordChannelSuggestion
    public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestChannels(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final EssentialsDiscord plugin = EssentialsDiscord.getPlugin(EssentialsDiscord.class);
        final CommandSource source = new CommandSource((Essentials) plugin.getEss(), context.getSource().getSender());
        final JDADiscordService jda = (JDADiscordService) plugin.getJda();
        for (final String channel : jda.getSettings().getChannelNames()) {
            if (source.isAuthorized("essentials.discordbroadcast." + channel)) {
                builder.suggest(channel);
            }
        }
        return builder.buildFuture();
    }

    @DiscordEmoteSuggestion
    public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestEmotes(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final String current = builder.getRemaining();
        if (!current.isEmpty() && current.charAt(0) == ':' && (current.length() == 1 || current.charAt(current.length() - 1) != ':')) {
            final EssentialsDiscord plugin = EssentialsDiscord.getPlugin(EssentialsDiscord.class);
            final JDADiscordService jda = (JDADiscordService) plugin.getJda();
            for (final RichCustomEmoji emote : jda.getGuild().getEmojiCache()) {
                builder.suggest(":" + emote.getName() + ":");
            }
        }
        return builder.buildFuture();
    }
}
