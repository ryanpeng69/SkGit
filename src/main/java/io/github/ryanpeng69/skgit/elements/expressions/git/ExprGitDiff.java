package io.github.ryanpeng69.skgit.elements.expressions.git;

import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.skript.lang.util.SimpleExpression;
import ch.njol.util.Kleenean;
import com.github.shanebeee.skr.Registration;
import io.github.ryanpeng69.skgit.SkGit;
import io.github.ryanpeng69.skgit.features.GitDiff;
import org.bukkit.event.Event;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.revwalk.RevCommit;
import org.jetbrains.annotations.Nullable;

public class ExprGitDiff extends SimpleExpression<String> {
    public static void register(Registration reg) {
        reg.newSimpleExpression(ExprGitDiff.class, String.class,
                        "(diff|patch) [(of|for) [file] %-string%] between %gitcommit% and %gitcommit% in %git%")
                .name("Git - Diff")
                .description("Gets the unified diff between two commits, or between a commit and the working tree when the newer commit is none, optionally limited to one file.")
                .examples("""
                        send diff between {_old} and {_new} in {_git}
                        send diff between {_old} and {_} in {_git}
                        send diff of "README.md" between {_old} and {_new} in {_git}""")
                .since("1.1.0")
                .register();
    }

    private Expression<RevCommit> oldCommit;
    private Expression<RevCommit> newCommit;
    private Expression<Git> git;
    private Expression<String> filePath;

    @SuppressWarnings("unchecked")
    @Override
    public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
        if (expressions.length == 3) {
            oldCommit = (Expression<RevCommit>) expressions[0];
            newCommit = (Expression<RevCommit>) expressions[1];
            git = (Expression<Git>) expressions[2];
        } else {
            filePath = (Expression<String>) expressions[0];
            oldCommit = (Expression<RevCommit>) expressions[1];
            newCommit = (Expression<RevCommit>) expressions[2];
            git = (Expression<Git>) expressions[3];
        }
        return true;
    }

    @Override
    protected String @Nullable [] get(Event event) {
        RevCommit oldValue = oldCommit.getSingle(event);
        RevCommit newValue = newCommit.getSingle(event);
        Git gitValue = git.getSingle(event);
        if (oldValue == null || gitValue == null) return new String[0];
        String path = filePath == null ? null : filePath.getSingle(event);
        if (filePath != null && path == null) return new String[0];

        try {
            return new String[]{path == null
                    ? GitDiff.format(gitValue, oldValue, newValue)
                    : GitDiff.formatFile(gitValue, oldValue, newValue, path)};
        } catch (Exception e) {
            SkGit.throwError(e);
            return new String[0];
        }
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public Class<? extends String> getReturnType() {
        return String.class;
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return "diff between commits";
    }
}