package io.github.ryanpeng69.skgit;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.ryanpeng69.skgit.features.Examples;
import io.github.ryanpeng69.skgit.features.SkriptCodeHighlighter;
import io.github.ryanpeng69.skgit.features.Updater;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;

public class SkGitCmd {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommandTree() {
        return Commands.literal("skgit")
                .executes(context -> {
                    CommandSender sender = context.getSource().getSender();
                    sender.sendRichMessage("<red>Sk</red><gold>Git</gold> <gray>" + SkGit.getInstance().getPluginMeta().getVersion() +
                            "</gray> by <click:open_url:'https://github.com/ryanpeng69'><gold>RyanPeng69</gold>");
                    String description = SkGit.getInstance().getPluginMeta().getDescription();
                    if (description != null) sender.sendRichMessage(description);
                    sender.sendRichMessage("<gray><st>                                                                ");
                    if (
                        sendHelp(sender, "skgit.command.reload", "skgit reload", "Reloads config and credentials.") ||
                        sendHelp(sender, "skgit.command.examples", "skgit examples", "List or get example scripts of SkGit.") ||
                        sendHelp(sender, "skgit.command.update", "skgit update", "Checks for new updates.")
                    ) sender.sendRichMessage("<gray><st>                                                                ");
                    sender.sendRichMessage("  <click:open_url:'https://github.com/ryanpeng69/SkGit'><yellow>GitHub<reset>" +
//                            " <gray>| </gray>" +
//                            "<click:open_url:'https://modrinth.com/plugin/SkGit'><yellow>Modrinth<reset>" +
                            " <gray>| </gray>" +
                            "<click:open_url:'https://skdocs.org/docs?addon=SkGit'><yellow>SkDocs<reset>" +
                            " <gray>| </gray>" +
                            "<click:open_url:'https://skripthub.net/docs/?addon=SkGit'><yellow>SkriptHub<reset>" +
                            " <gray>| </gray>" +
                            "<click:open_url:'https://docs.skunity.com/syntax/search/addon:SkGit'><yellow>skUnity<reset>"
                    );
                    sender.sendRichMessage("<gray><st>                                                                ");
                    return 1;
                })
                .then(Commands.literal("reload")
                        .requires(source -> source.getSender().hasPermission("skgit.command.reload"))
                        .executes(context -> {
                            SkGit.loadConfig();
                            context.getSource().getSender().sendRichMessage("<green>Reloaded config and credentials");
                            return 1;
                        }))
                .then(Commands.literal("update")
                        .requires(source -> source.getSender().hasPermission("skgit.command.update"))
                        .executes(context -> {
                            Updater.checkUpdate().thenAccept(update -> {
                                String msg;
                                if (update == null) {
                                    msg = "<red>Error occurred while checking update";
                                } else if (update.equals("latest")) {
                                    msg = "<green>Up to date";
                                } else {
                                    msg = "<green>New release: " + update;
                                }
                                context.getSource().getSender().sendRichMessage(msg);
                            });
                            return 1;
                        }))
                .then(Commands.literal("examples")
                        .requires(source -> source.getSender().hasPermission("skgit.command.examples"))
                        .executes(context -> {
                            for (Examples example : Examples.values()) {
                                Component m = Component.text(example.name)
                                        .append(Component.text(" - ", NamedTextColor.DARK_GRAY))
                                        .append(Component.text(example.description, NamedTextColor.GRAY))
                                        .hoverEvent(HoverEvent.showText(SkriptCodeHighlighter.highlightBlock(example.getContent())))
                                        .clickEvent(ClickEvent.runCommand("skgit examples " + example.name));
                                context.getSource().getSender().sendMessage(m);
                            }
                            return 1;
                        })
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                .requires(source -> source.getSender().hasPermission("skgit.command.examples.apply"))
                                .suggests((stack, builder) -> {
                                    for (Examples e : Examples.values()) {
                                        if (e.name.toLowerCase().contains(builder.getRemainingLowerCase())) builder.suggest(e.name);
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(context -> {
                                    Examples e = Examples.getExample(context.getArgument("name", String.class));
                                    if (e == null) {
                                        context.getSource().getSender().sendRichMessage("<click:run_command:'skgit examples'><red>Unknown example: <gold>" + context.getArgument("name", String.class) +
                                                "</gold>. Type <gold>/skgit examples</gold> to view examples");
                                        return 0;
                                    } else {
                                        String rst = e.save();
                                        if (rst == null) {
                                            context.getSource().getSender().sendRichMessage("<red>Error occurred while saving example, see console for more information");
                                            return 0;
                                        } else {
                                            context.getSource().getSender().sendRichMessage("<green>Successfully saved example to " + rst);
                                            return 1;
                                        }
                                    }
                                })));
    }

    private static boolean sendHelp(CommandSender sender, String perm, String cmd, String desc) {
        if (!sender.hasPermission(perm)) return false;
        sender.sendRichMessage("  <click:run_command:'<cmd>'><gold>/<cmd> <yellow><desc>",
                Placeholder.unparsed("cmd", cmd),
                Placeholder.unparsed("desc", desc)
        );
        return true;
    }
}
