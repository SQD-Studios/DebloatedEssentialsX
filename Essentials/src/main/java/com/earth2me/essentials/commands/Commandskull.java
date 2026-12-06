package com.earth2me.essentials.commands;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.EnumUtil;
import com.earth2me.essentials.utils.MaterialUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.ess3.api.TranslatableException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("skull")
@Aliases({"eskull", "playerskull", "eplayerskull", "head", "ehead"})
@Permission("essentials.skull")
public class Commandskull {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]+$");
    private static final Pattern URL_VALUE_PATTERN = Pattern.compile("^[0-9a-fA-F]{64}$");
    private static final Pattern BASE_64_PATTERN = Pattern.compile("^[A-Za-z0-9+/=]{180}$");
    private static final Material SKULL_ITEM = EnumUtil.getMaterial("PLAYER_HEAD", "SKULL_ITEM");

    private final Essentials essentials;
    private final boolean playerProfileSupported;
    private final boolean paperPlayerProfileSupported;

    public Commandskull(final Essentials essentials) {
        this.essentials = essentials;

        boolean playerProfileSupported = true;
        try {
            Class.forName("org.bukkit.profile.PlayerProfile");
        } catch (final ClassNotFoundException ignored) {
            playerProfileSupported = false;
        }
        this.playerProfileSupported = playerProfileSupported;

        boolean paperPlayerProfileSupported = false;
        try {
            final Class<?> paperProfileClass = Class.forName("com.destroystokyo.paper.profile.PlayerProfile");
            Server.class.getMethod("createProfile", UUID.class);
            SkullMeta.class.getMethod("setPlayerProfile", paperProfileClass);
            paperPlayerProfileSupported = true;
        } catch (final ClassNotFoundException | NoSuchMethodException ignored) {
        }
        this.paperPlayerProfileSupported = paperPlayerProfileSupported;
    }

    @Executes
    void run(final CommandSender sender) {
        execute(sender, null, null);
    }

    @Executes
    void runWithOwner(final CommandSender sender, @SkullPlayerSuggestions @StringArg(WORD) final String owner) {
        execute(sender, owner, null);
    }

    @Executes
    void runWithOwnerAndRecipient(final CommandSender sender, @SkullPlayerSuggestions @StringArg(WORD) final String owner, @SkullPlayerSuggestions @StringArg(WORD) final String recipient) {
        execute(sender, owner, recipient);
    }

    private void execute(final CommandSender commandSender, final String ownerArgument, final String recipientName) {
        essentials.recordCommand("skull");
        final CommandSource sender = new CommandSource(essentials, commandSender);
        if (!(commandSender instanceof Player sourcePlayer)) {
            essentials.showError(sender, new TranslatableException("onlyPlayers", "skull"), "skull");
            return;
        }

        final User source = essentials.getUser(sourcePlayer);
        try {
            final User recipient = recipientName == null
                    ? source
                    : essentials.matchUser(essentials.getServer(), source, recipientName, false, false);
            final String owner;
            if (ownerArgument != null && recipient.isAuthorized("essentials.skull.others")) {
                if (BASE_64_PATTERN.matcher(ownerArgument).matches()) {
                    try {
                        final String decoded = new String(Base64.getDecoder().decode(ownerArgument));
                        final JsonObject jsonObject = JsonParser.parseString(decoded).getAsJsonObject();
                        final String url = jsonObject
                                .getAsJsonObject("textures")
                                .getAsJsonObject("SKIN")
                                .get("url")
                                .getAsString();
                        owner = url.substring(url.lastIndexOf("/") + 1);
                    } catch (final Exception exception) {
                        throw new TranslatableException("skullInvalidBase64");
                    }

                    if (!URL_VALUE_PATTERN.matcher(owner).matches()) {
                        throw new TranslatableException("skullInvalidBase64");
                    }
                } else if (!NAME_PATTERN.matcher(ownerArgument).matches()) {
                    throw new TranslatableException("alphaNames");
                } else {
                    owner = ownerArgument;
                }
            } else {
                owner = source.getName();
            }

            ItemStack itemSkull = source.getItemInHand();
            final SkullMeta metaSkull;
            boolean spawn = false;

            if (itemSkull != null && MaterialUtil.isPlayerHead(itemSkull) && source == recipient) {
                metaSkull = (SkullMeta) itemSkull.getItemMeta();
            } else if (source == recipient ? source.isAuthorized("essentials.skull.spawn") : source.isAuthorized("essentials.skull.spawn.others")) {
                itemSkull = new ItemStack(SKULL_ITEM);
                metaSkull = (SkullMeta) itemSkull.getItemMeta();
                spawn = true;
            } else {
                throw new TranslatableException("invalidSkull");
            }

            if (metaSkull.hasOwner() && !source.isAuthorized("essentials.skull.modify")) {
                throw new TranslatableException("noPermissionSkull");
            }

            editSkull(source, recipient, itemSkull, metaSkull, owner, spawn);
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "skull");
        }
    }

    private void editSkull(final User user, final User receive, final ItemStack stack, final SkullMeta skullMeta, final String owner, final boolean spawn) {
        essentials.runTaskAsynchronously(() -> {
            String shortOwnerName;
            if (URL_VALUE_PATTERN.matcher(owner).matches()) {
                if (!playerProfileSupported) {
                    user.sendTl("unsupportedFeature");
                    return;
                }

                final URL url;
                try {
                    url = URI.create("https://textures.minecraft.net/texture/" + owner).toURL();
                } catch (final MalformedURLException exception) {
                    throw new RuntimeException(exception);
                }

                if (paperPlayerProfileSupported) {
                    final PlayerProfile profile = essentials.getServer().createProfile(UUID.randomUUID());
                    profile.getTextures().setSkin(url);
                    skullMeta.setPlayerProfile(profile);
                } else {
                    final org.bukkit.profile.PlayerProfile profile = essentials.getServer().createPlayerProfile(UUID.randomUUID());
                    profile.getTextures().setSkin(url);
                    skullMeta.setOwnerProfile(profile);
                }

                shortOwnerName = owner.substring(0, 7);
            } else {
                if (paperPlayerProfileSupported) {
                    try {
                        PlayerProfile profile = essentials.getServer().createProfile(null, owner);
                        profile = profile.update().join();
                        skullMeta.setPlayerProfile(profile);
                        if (!skullMeta.hasOwner()) {
                            final OfflinePlayer offline = essentials.getServer().getOfflinePlayer(owner);
                            skullMeta.setOwningPlayer(offline);
                        }

                        shortOwnerName = owner;
                    } catch (final Exception exception) {
                        skullMeta.setOwner(owner);
                        shortOwnerName = owner;
                    }
                } else if (playerProfileSupported) {
                    try {
                        org.bukkit.profile.PlayerProfile profile = essentials.getServer().createPlayerProfile(null, owner);
                        profile = profile.update().join();
                        skullMeta.setOwnerProfile(profile);
                        if (!skullMeta.hasOwner()) {
                            final OfflinePlayer offline = essentials.getServer().getOfflinePlayer(owner);
                            skullMeta.setOwningPlayer(offline);
                        }

                        shortOwnerName = owner;
                    } catch (final Exception exception) {
                        skullMeta.setOwner(owner);
                        shortOwnerName = owner;
                    }
                } else {
                    skullMeta.setOwner(owner);
                    shortOwnerName = owner;
                }
            }
            skullMeta.displayName(Component.text("Skull of " + shortOwnerName, NamedTextColor.WHITE));

            final String shortNameFinal = shortOwnerName;
            essentials.scheduleSyncDelayedTask(() -> {
                stack.setItemMeta(skullMeta);
                if (spawn) {
                    Inventories.addItem(receive.getBase(), stack);
                    receive.sendTl("givenSkull", shortNameFinal);
                    if (user != receive) {
                        user.sendTl("givenSkullOther", receive.getDisplayName(), shortNameFinal);
                    }
                    return;
                }
                user.sendTl("skullChanged", shortNameFinal);
            });
        });
    }

    @CustomSuggestion
    public @interface SkullPlayerSuggestions {
    }

    @SkullPlayerSuggestions
    public static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestPlayers(
            final com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack> context,
            final com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        final CommandSource sender = new CommandSource(essentials, context.getSource().getSender());
        if (context.getSource().getSender() instanceof Player player) {
            final User user = essentials.getUser(player);
            if (user.isAuthorized("essentials.skull.others")) {
                for (final Player onlinePlayer : essentials.getOnlinePlayers()) {
                    if (essentials.canInteractWith(sender, essentials.getUser(onlinePlayer))) {
                        builder.suggest(onlinePlayer.getName());
                    }
                }
            } else {
                builder.suggest(user.getName());
            }
        }
        return builder.buildFuture();
    }
}
