package io.github.ryanpeng69.skgit.elements.effects;

import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import com.github.shanebeee.skr.Registration;
import io.github.ryanpeng69.skgit.SkGit;
import org.bukkit.event.Event;
import org.eclipse.jgit.pgm.JGitCommandRunner;
import org.jetbrains.annotations.Nullable;

public class EffRunGitCommand  extends Effect {
    public static void register(Registration reg) {
        reg.newEffect(EffRunGitCommand.class, "(run|execute) git (command|cmd)[s] %strings%")
                .name("Run Git Command")
                .description("Runs each provided JGit CLI command in order.")
                .examples("""
                        run git command "init"
                        run git cmd "init" and "add -A"
                        """)
                .since("1.1.0")
                .register();
    }

    private Expression<String> commands;

    @SuppressWarnings("unchecked")
    @Override
    public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
        this.commands = (Expression<String>) expressions[0];
        return true;
    }

    @Override
    protected void execute(Event event) {
        String[] gitCommands = commands.getArray(event);
        if (gitCommands == null) return;

        for (String command : gitCommands) {
            if (command == null || command.isBlank()) continue;
            try {
                String[] args = command.trim().split("\\s+(?=(?:[^\"']*|\"[^\"]*\"|'[^']*')*$)");
                for (int i = 0; i < args.length; i++) {
                    args[i] = unquoteArgument(args[i]);
                }

                int exitCode = JGitCommandRunner.executeCommand(args);
                if (exitCode == 0) {
                    SkGit.logAction("Successfully ran Git command: " + command);
                } else {
                    SkGit.throwError("Failed to run Git command: " + command + " (exit code: " + exitCode + ")");
                }
            } catch (Exception e) {
                SkGit.throwError("Failed to run Git command: " + command + "\nCause: " + e.getMessage());
            }
        }
    }

    private static String unquoteArgument(String argument) {
        if (argument.length() >= 2) {
            char quote = argument.charAt(0);
            if ((quote == '"' || quote == '\'') && argument.charAt(argument.length() - 1) == quote) {
                return argument.substring(1, argument.length() - 1);
            }
        }
        return argument;
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return "run Git command " + commands.toString(event, debug);
    }
}
