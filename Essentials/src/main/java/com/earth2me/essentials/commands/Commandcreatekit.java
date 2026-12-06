package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.DateUtil;
import com.earth2me.essentials.utils.PasteUtil;
import net.ess3.api.TranslatableException;
import net.ess3.provider.SerializationProvider;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.BufferedWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import static com.earth2me.essentials.I18n.tlLiteral;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("createkit")
@Aliases({"kitcreate", "createk", "kc", "ck"})
@Permission("essentials.createkit")
public class Commandcreatekit {
    private final Essentials essentials;

    public Commandcreatekit(final Essentials essentials) {
        this.essentials = essentials;
    }

    // /createkit <name> <delay>
    @Executes
    void run(final @Executor Player player) {
        createKit(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @StringArg(WORD) final String kitName) {
        createKit(player, kitName, null);
    }

    @Executes
    void run(final @Executor Player player, @StringArg(WORD) final String kitName, @StringArg(WORD) final String delayArgument) {
        createKit(player, kitName, delayArgument);
    }

    private void createKit(final Player player, final String kitName, final String delayArgument) {
        essentials.recordCommand("createkit");
        final User user = essentials.getUser(player);
        final CommandSource sender = user.getSource();
        try {
            if (kitName == null || delayArgument == null) {
                throw new NotEnoughArgumentsException();
            }

            // Command handler will auto fail if this fails.
            final long delay = Long.parseLong(delayArgument);
            final ItemStack[] items = Inventories.getInventory(user.getBase(), true);
            final List<String> list = new ArrayList<>();

            final SerializationProvider serializationProvider = essentials.provider(SerializationProvider.class);
            boolean useSerializationProvider = essentials.getSettings().isUseBetterKits();

            if (useSerializationProvider && serializationProvider == null) {
                essentials.showError(sender, new TranslatableException("createKitUnsupported"), "createkit");
                useSerializationProvider = false;
            }

            for (int i = 0; i < items.length; i++) {
                final ItemStack item = items[i];
                if (item != null && item.getType() != null && item.getType() != Material.AIR) {
                    final String serialized;
                    if (useSerializationProvider) {
                        serialized = "slot:" + i + " @" + Base64Coder.encodeLines(serializationProvider.serializeItem(item));
                    } else {
                        serialized = "slot:" + i + " " + essentials.getItemDb().serialize(item);
                    }
                    list.add(serialized);
                }
            }
            // Some users might want to directly write to config knowing the consequences. *shrug*
            if (!essentials.getSettings().isPastebinCreateKit()) {
                essentials.getKits().addKit(kitName, list, delay);
                user.sendTl("createdKit", kitName, list.size(), delay);
            } else {
                uploadPaste(sender, kitName, delay, list);
            }
        } catch (final Exception exception) {
            essentials.showError(sender, exception, "createkit");
        }
    }

    private void uploadPaste(final CommandSource sender, final String kitName, final long delay, final List<String> list) {
        essentials.runTaskAsynchronously(() -> {
            try {
                final StringWriter sw = new StringWriter();
                final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().sink(() -> new BufferedWriter(sw)).indent(2).nodeStyle(NodeStyle.BLOCK).build();

                final ConfigurationNode config = loader.createNode();
                config.node("kits", kitName, "delay").set(delay);
                config.node("kits", kitName, "items").set(list);

                sw.append("# Copy the kit code below into the kits section in your config.yml file\n");
                loader.save(config);

                final String fileContents = sw.toString();

                final CompletableFuture<PasteUtil.PasteResult> future = PasteUtil.createPaste(Collections.singletonList(new PasteUtil.PasteFile("kit_" + kitName + ".yml", fileContents)));
                future.thenAccept(result -> {
                    if (result != null) {
                        final String separator = tlLiteral("createKitSeparator");
                        final String delayFormat = delay <= 0 ? "0" : DateUtil.formatDateDiff(System.currentTimeMillis() + (delay * 1000));
                        sender.sendMessage(separator);
                        sender.sendTl("createKitSuccess", kitName, delayFormat, result.getPasteUrl());
                        sender.sendMessage(separator);
                        if (essentials.getSettings().isDebug()) {
                            essentials.getLogger().info(sender.getSender().getName() + " created a kit: " + result.getPasteUrl());
                        }
                    }
                });
                future.exceptionally(throwable -> {
                    sender.sendTl("createKitFailed", kitName);
                    essentials.getLogger().log(Level.SEVERE, "Error creating kit: ", throwable);
                    return null;
                });
            } catch (Exception e) {
                sender.sendTl("createKitFailed", kitName);
                essentials.getLogger().log(Level.SEVERE, "Error creating kit: ", e);
            }
        });
    }
}
