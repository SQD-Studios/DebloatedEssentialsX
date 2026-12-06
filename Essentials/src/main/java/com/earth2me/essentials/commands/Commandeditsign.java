package com.earth2me.essentials.commands;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;
import com.earth2me.essentials.utils.NumberUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.HangingSign;
import org.bukkit.block.data.type.WallHangingSign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("editsign")
@Aliases({"sign", "esign", "eeditsign"})
@Permission("essentials.editsign")
public class Commandeditsign {
    private final Essentials essentials;

    public Commandeditsign(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        execute(player, null, null, null);
    }

    @Executes
    void run(final @Executor Player player, @ActionSuggestions @StringArg(WORD) final String action) {
        execute(player, action, null, null);
    }

    @Executes
    void run(final @Executor Player player, @ActionSuggestions @StringArg(WORD) final String action, @LineSuggestions @StringArg(WORD) final String line) {
        execute(player, action, line, null);
    }

    @Executes
    void run(final @Executor Player player, @ActionSuggestions @StringArg(WORD) final String action, @LineSuggestions @StringArg(WORD) final String line, @CurrentLineSuggestions @StringArg(GREEDY) final String text) {
        execute(player, action, line, text);
    }

    private void execute(final Player player, final String action, final String lineArgument, final String text) {
        essentials.recordCommand("editsign");
        final User user = essentials.getUser(player);
        try {
            if (action == null || (lineArgument != null && !NumberUtil.isInt(lineArgument))) {
                throw new NotEnoughArgumentsException();
            }

            final Block target = user.getTargetBlock(5);
            if (!(target.getState() instanceof Sign targetSign)) {
                throw new TranslatableException("editsignCommandTarget");
            }
            final ModifiableSign sign = wrapSign(targetSign, user);
            try {
                if (action.equalsIgnoreCase("set") && lineArgument != null && text != null) {
                    final String[] existingLines = sign.getLines();
                    final int line = Integer.parseInt(lineArgument) - 1;
                    final String formattedText = FormatUtil.formatString(user, "essentials.editsign", text).trim();
                    if (PlainTextComponentSerializer.plainText().serialize(LegacyComponentSerializer.legacySection().deserialize(formattedText)).length() > 15 && !user.isAuthorized("essentials.editsign.unlimited")) {
                        throw new TranslatableException("editsignCommandLimit");
                    }
                    existingLines[line] = formattedText;
                    if (callSignEvent(sign, user, existingLines)) {
                        return;
                    }

                    user.sendTl("editsignCommandSetSuccess", line + 1, formattedText);
                } else if (action.equalsIgnoreCase("clear")) {
                    final String[] existingLines = sign.getLines();
                    if (lineArgument == null) {
                        for (int i = 0; i < 4; i++) {
                            existingLines[i] = "";
                        }

                        if (callSignEvent(sign, user, existingLines)) {
                            return;
                        }
                        user.sendTl("editsignCommandClear");
                    } else {
                        final int line = Integer.parseInt(lineArgument) - 1;
                        existingLines[line] = "";
                        if (callSignEvent(sign, user, existingLines)) {
                            return;
                        }
                        user.sendTl("editsignCommandClearLine", line + 1);
                    }
                } else if (action.equalsIgnoreCase("copy")) {
                    final int line = getLineIndex(lineArgument);
                    if (line == -1) {
                        for (int i = 0; i < 4; i++) {
                            user.getSignCopy().set(i, FormatUtil.unformatString(user, "essentials.editsign", sign.getLine(i)));
                        }
                        user.sendTl("editsignCopy", "editsign");
                    } else {
                        user.getSignCopy().set(line, FormatUtil.unformatString(user, "essentials.editsign", sign.getLine(line)));
                        user.sendTl("editsignCopyLine", line + 1, "editsign");
                    }
                } else if (action.equalsIgnoreCase("paste")) {
                    final int line = getLineIndex(lineArgument);
                    final String[] existingLines = sign.getLines();
                    if (line == -1) {
                        for (int i = 0; i < 4; i++) {
                            existingLines[i] = FormatUtil.formatString(user, "essentials.editsign", user.getSignCopy().get(i));
                        }
                        if (callSignEvent(sign, user, existingLines)) {
                            return;
                        }
                        user.sendTl("editsignPaste", "editsign");
                    } else {
                        existingLines[line] = FormatUtil.formatString(user, "essentials.editsign", user.getSignCopy().get(line));
                        if (callSignEvent(sign, user, existingLines)) {
                            return;
                        }
                        user.sendTl("editsignPasteLine", line + 1, "editsign");
                    }
                } else {
                    throw new NotEnoughArgumentsException();
                }
            } catch (final IndexOutOfBoundsException exception) {
                throw new TranslatableException(exception, "editsignCommandNoLine");
            }
        } catch (final Exception exception) {
            essentials.showError(user.getSource(), exception, "editsign");
        }
    }

    @SuppressWarnings({"removal", "UnstableApiUsage"})
    private boolean callSignEvent(final ModifiableSign sign, final User user, final String[] lines) {
        if (sign.isWaxed() && !user.isAuthorized("essentials.editsign.waxed.exempt")) {
            return true;
        }
        final SignChangeEvent event = new SignChangeEvent(sign.getBlock(), user.getBase(), lines, sign.isFront() ? Side.FRONT : Side.BACK);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            if (essentials.getSettings().isDebug()) {
                essentials.getLogger().info("SignChangeEvent canceled for /editsign execution by " + user.getName());
            }
            return true;
        }

        for (int i = 0; i < 4; i++) {
            sign.setLine(i, lines[i]);
        }
        sign.update();
        return false;
    }

    @CustomSuggestion
    public @interface ActionSuggestions {
    }

    @ActionSuggestions
    @SuppressWarnings("unused")
    public static CompletableFuture<Suggestions> suggestActions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        return builder.suggest("set").suggest("clear").suggest("copy").suggest("paste").buildFuture();
    }

    @CustomSuggestion
    public @interface LineSuggestions {
    }

    @LineSuggestions
    @SuppressWarnings("unused")
    public static CompletableFuture<Suggestions> suggestLines(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        return builder.suggest("1").suggest("2").suggest("3").suggest("4").buildFuture();
    }

    @CustomSuggestion
    public @interface CurrentLineSuggestions {
    }

    @CurrentLineSuggestions
    public static CompletableFuture<Suggestions> suggestCurrentLine(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Essentials essentials = JavaPlugin.getPlugin(Essentials.class);
        if (!(context.getSource().getSender() instanceof Player player)) {
            return builder.buildFuture();
        }

        final String[] arguments = context.getInput().trim().split("\\s+");
        if (arguments.length < 3 || !arguments[1].equalsIgnoreCase("set") || !NumberUtil.isInt(arguments[2])) {
            return builder.buildFuture();
        }

        final int line = Integer.parseInt(arguments[2]) - 1;
        if (line < 0 || line > 3) {
            return builder.buildFuture();
        }
        final User user = essentials.getUser(player);
        final Block target = user.getTargetBlock(5);
        if (target.getState() instanceof Sign targetSign) {
            builder.suggest(FormatUtil.unformatString(user, "essentials.editsign", wrapSign(targetSign, user).getLine(line)));
        }
        return builder.buildFuture();
    }

    private int getLineIndex(final String lineArgument) {
        return lineArgument == null ? -1 : Integer.parseInt(lineArgument) - 1;
    }

    private static ModifiableSign wrapSign(final Sign sign, final User user) {
        final Vector eyeLocLessSign = user.getBase().getEyeLocation().toVector().subtract(sign.getLocation().add(.5, .5, .5).toVector());
        final BlockData signBlockData = sign.getBlockData();

        final BlockFace signDirection = switch (signBlockData) {
            case org.bukkit.block.data.type.Sign sign1 -> sign1.getRotation();
            case WallSign wallSign -> wallSign.getFacing();
            case HangingSign hangingSign -> hangingSign.getRotation();
            case WallHangingSign wallHangingSign -> wallHangingSign.getFacing();
            default -> throw new IllegalStateException("Unknown block data for sign: " + signBlockData.getClass());
        };

        final Side side = eyeLocLessSign.dot(signDirection.getDirection()) > 0 ? Side.FRONT : Side.BACK;

        return new ModifiableSign(sign) {
            @Override
            String[] getLines() {
                return sign.getSide(side).lines().stream()
                        .map(LegacyComponentSerializer.legacySection()::serialize)
                        .toArray(String[]::new);
            }

            @Override
            String getLine(final int line) {
                return LegacyComponentSerializer.legacySection().serialize(sign.getSide(side).line(line));
            }

            @Override
            void setLine(final int line, final String text) {
                sign.getSide(side).line(line, LegacyComponentSerializer.legacySection().deserialize(text));
            }

            @Override
            boolean isFront() {
                return side == Side.FRONT;
            }

            @Override
            boolean isWaxed() {
                return sign.isWaxed();
            }
        };
    }

    private abstract static class ModifiableSign {
        protected final Sign sign;

        protected ModifiableSign(final Sign sign) {
            this.sign = sign;
        }

        abstract String getLine(int line);

        abstract String[] getLines();

        abstract void setLine(int line, String text);

        abstract boolean isFront();

        abstract boolean isWaxed();

        Block getBlock() {
            return sign.getBlock();
        }

        void update() {
            sign.update();
        }
    }
}
