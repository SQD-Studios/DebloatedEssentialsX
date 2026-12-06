package com.earth2me.essentials.commands;

import com.earth2me.essentials.CommandSource;
import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.craftbukkit.Inventories;
import com.earth2me.essentials.utils.EnumUtil;
import com.earth2me.essentials.utils.FormatUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.ess3.api.TranslatableException;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.CustomSuggestion;
import net.strokkur.commands.Executes;
import net.strokkur.commands.arguments.StringArg;
import net.strokkur.commands.paper.Executor;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.concurrent.CompletableFuture;

import static net.strokkur.commands.arguments.StringArgType.GREEDY;
import static net.strokkur.commands.arguments.StringArgType.WORD;

@Command("book")
@Aliases("ebook")
@Permission("essentials.book")
public class Commandbook {

    private static final Material WRITABLE_BOOK = EnumUtil.getMaterial("WRITABLE_BOOK", "BOOK_AND_QUILL");
    private final Essentials essentials;

    public Commandbook(final Essentials essentials) {
        this.essentials = essentials;
    }

    @Executes
    void run(final @Executor Player player) {
        runBook(player, null, null);
    }

    @Executes
    void run(final @Executor Player player, @ActionSuggestions @StringArg(WORD) final String action) {
        runBook(player, action, null);
    }

    @Executes
    void run(final @Executor Player player, @ActionSuggestions @StringArg(WORD) final String action, @ValueSuggestions @StringArg(GREEDY) final String value) {
        runBook(player, action, value);
    }

    private void runBook(final Player player, final String action, final String value) {
        essentials.recordCommand("book");
        final User user = essentials.getUser(player);
        try {
            final ItemStack item = Inventories.getItemInMainHand(user.getBase());
            final String name = user.getName();
            if (item.getType() == Material.WRITTEN_BOOK) {
                final BookMeta bookMeta = (BookMeta) item.getItemMeta();

                if (value != null && action.equalsIgnoreCase("author")) {
                    if (user.isAuthorized("essentials.book.author") && (isAuthor(bookMeta, name) || user.isAuthorized("essentials.book.others"))) {
                        final String newAuthor = FormatUtil.formatString(user, "essentials.book.author", value).trim();
                        bookMeta.setAuthor(newAuthor);
                        item.setItemMeta(bookMeta);
                        user.sendTl("bookAuthorSet", newAuthor);
                    } else {
                        throw new TranslatableException("denyChangeAuthor");
                    }
                } else if (value != null && action.equalsIgnoreCase("title")) {
                    if (user.isAuthorized("essentials.book.title") && (isAuthor(bookMeta, name) || user.isAuthorized("essentials.book.others"))) {
                        final String newTitle = FormatUtil.formatString(user, "essentials.book.title", value).trim();
                        bookMeta.setTitle(newTitle);
                        item.setItemMeta(bookMeta);
                        user.sendTl("bookTitleSet", newTitle);
                    } else {
                        throw new TranslatableException("denyChangeTitle");
                    }
                } else {
                    if (isAuthor(bookMeta, name) || user.isAuthorized("essentials.book.others")) {
                        final ItemStack newItem = new ItemStack(WRITABLE_BOOK, item.getAmount());
                        final BookMeta writableMeta = (BookMeta) newItem.getItemMeta();
                        writableMeta.pages(bookMeta.pages());
                        newItem.setItemMeta(writableMeta);
                        Inventories.setItemInMainHand(user.getBase(), newItem);
                        user.sendTl("editBookContents");
                    } else {
                        throw new TranslatableException("denyBookEdit");
                    }
                }
            } else if (item.getType() == WRITABLE_BOOK) {
                final BookMeta bookMeta = (BookMeta) item.getItemMeta();
                if (!user.isAuthorized("essentials.book.author")) {
                    bookMeta.setAuthor(name);
                }
                final ItemStack newItem = new ItemStack(Material.WRITTEN_BOOK, item.getAmount());
                final BookMeta signedMeta = (BookMeta) newItem.getItemMeta();
                signedMeta.setAuthor(bookMeta.getAuthor());
                signedMeta.setTitle(bookMeta.getTitle());
                signedMeta.pages(bookMeta.pages());
                newItem.setItemMeta(signedMeta);
                Inventories.setItemInMainHand(user.getBase(), newItem);
                user.sendTl("bookLocked");
            } else {
                throw new TranslatableException("holdBook");
            }
        } catch (final Exception exception) {
            essentials.showError(new CommandSource(essentials, player), exception, "book");
        }
    }

    private boolean isAuthor(final BookMeta bmeta, final String player) {
        final String author = bmeta.getAuthor();
        return author != null && author.equalsIgnoreCase(player);
    }

    @CustomSuggestion
    public @interface ActionSuggestions {
    }

    @ActionSuggestions
    public static CompletableFuture<Suggestions> suggestActions(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        builder.suggest("sign").suggest("unsign");
        if (sender.hasPermission("essentials.book.author")) {
            builder.suggest("author");
        }
        if (sender.hasPermission("essentials.book.title")) {
            builder.suggest("title");
        }
        return builder.buildFuture();
    }

    @CustomSuggestion
    public @interface ValueSuggestions {
    }

    @ValueSuggestions
    public static CompletableFuture<Suggestions> suggestValues(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final CommandSender sender = context.getSource().getSender();
        if (sender.hasPermission("essentials.book.author")) {
            for (final Player player : Bukkit.getOnlinePlayers()) {
                builder.suggest(player.getName());
            }
            builder.suggest("Herobrine");
        }
        return builder.buildFuture();
    }
}
