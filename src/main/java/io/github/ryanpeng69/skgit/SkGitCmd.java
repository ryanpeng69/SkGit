package io.github.ryanpeng69.skgit;

import com.github.shanebeee.skr.JsonDocGenerator;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.ryanpeng69.skgit.features.Examples;
import io.github.ryanpeng69.skgit.features.SkriptCodeHighlighter;
import io.github.ryanpeng69.skgit.features.Updater;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class SkGitCmd {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommandTree() {
        return Commands.literal("skgit")
                .executes(context -> {
                    CommandSender sender = context.getSource().getSender();
                    sender.sendRichMessage("<red>Sk</red><gold>Git</gold> <gray>" + SkGit.getInstance().getPluginMeta().getVersion() +
                            "</gray> by <click:open_url:'https://github.com/ryanpeng69'><gold>RyanPeng69</gold>");
                    String description = SkGit.getInstance().getPluginMeta().getDescription();
                    if (description != null) sender.sendRichMessage(description);
                    if (sender.hasPermission("op")) {
                        sender.sendRichMessage("<gray><st>                                                                ");
                        sender.sendRichMessage("  <click:run_command:'skgit reload'><gold>/skgit reload <yellow>Reloads config and credentials.");
                        sender.sendRichMessage("  <click:run_command:'skgit examples'><gold>/skgit examples [<name>] <yellow>Lists or gets an example script of SkGit.");
                        sender.sendRichMessage("  <click:run_command:'skgit update'><gold>/skgit update <yellow>Checks for new updates.");
                        sender.sendRichMessage("  <click:run_command:'skgit gendocs'><gold>/skgit gendocs <yellow>Generates syntax documentation,");
                    }
                    sender.sendRichMessage("<gray><st>                                                                ");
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
                        .requires(source -> source.getSender().hasPermission("op"))
                        .executes(context -> {
                            SkGit.loadConfig();
                            context.getSource().getSender().sendRichMessage("<green>Reloaded config and credentials");
                            return 1;
                        }))
                .then(Commands.literal("gendocs")
                        .requires(source -> source.getSender().hasPermission("op"))
                        .executes(context -> {
                            new JsonDocGenerator(SkGit.getInstance(), SkGit.getInstance().registration).generateDocs();
                            context.getSource().getSender().sendRichMessage("<Green>Docs generated, find it in plugins/SkGit/");
                            return 1;
                        }))
                .then(Commands.literal("update")
                        .requires(source -> source.getSender().hasPermission("op"))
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
                        .requires(source -> source.getSender().hasPermission("op"))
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
                                .suggests((_, builder) -> {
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
                                })))
                .then(Commands.literal("test")
                        .requires(source -> source.getSender().hasPermission("op"))
                        .then(Commands.literal("skriptHighlight")
                                .then(Commands.argument("code", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String code = context.getArgument("code", String.class);
                                            context.getSource().getSender().sendMessage(SkriptCodeHighlighter.highlightLine(code));
                                            return 1;
                                        }))
                                .executes(context -> {
                                    Dialog dialog = Dialog.create(builder -> builder.empty()
                                            .base(DialogBase.builder(Component.empty())
                                                    .body(List.of(
                                                            DialogBody.plainMessage(Component.text("Type the code to test in the following box."), 400)
                                                    )).inputs(List.of(
                                                            DialogInput.text("code", Component.text("Code"))
                                                                    .multiline(TextDialogInput.MultilineOptions.create(100, null))
                                                                    .maxLength(Integer.MAX_VALUE)
                                                                    .width(400)
                                                                    .build()
                                                    )).build())
                                            .type(DialogType.multiAction(List.of(
                                                            ActionButton.create(Component.text("Parse"), null, 400,
                                                                    DialogAction.customClick((view, audience) -> {
                                                                        String code = view.getText("code");
                                                                        audience.sendMessage(SkriptCodeHighlighter.highlightBlock(code));
                                                                    }, ClickCallback.Options.builder()
                                                                            .uses(1)
                                                                            .lifetime(ClickCallback.DEFAULT_LIFETIME)
                                                                            .build()))
                                                    )).build()
                                            )
                                    );
                                    context.getSource().getSender().showDialog(dialog);
                                    return 1;
                                })));
    }
}
