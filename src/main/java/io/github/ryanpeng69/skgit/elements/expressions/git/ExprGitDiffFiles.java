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
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.revwalk.RevCommit;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ExprGitDiffFiles extends SimpleExpression<String> {
    public static void register(Registration reg) {
        reg.newSimpleExpression(ExprGitDiffFiles.class, String.class,
                        ":(diff|added|new|deleted|removed|modified|changed) files between %gitcommit% and %gitcommit% (in|of) %git%")
                .name("Git - Diff Files")
                .description("""
                        Gets paths changed between two commits, or between a commit and the working tree when the newer commit is null. Renames are reported using the new path.
                        `diff`: all changes (+, -, ✏)
                        `added|new`: newly created files (+)
                        `deleted|removed`: deleted files (-)
                        `modified|changed`: edited files (✏)
                        """)
                .examples("send diff files between {_old} and {_new} in {_git}")
                .since("1.1.0")
                .register();
    }

    private Expression<RevCommit> oldCommit;
    private Expression<RevCommit> newCommit;
    private Expression<Git> git;
    private String mode;

    @SuppressWarnings("unchecked")
    @Override
    public boolean init(Expression<?>[] expressions, int matchedPattern, Kleenean isDelayed, SkriptParser.ParseResult parseResult) {
        oldCommit = (Expression<RevCommit>) expressions[0];
        newCommit = (Expression<RevCommit>) expressions[1];
        git = (Expression<Git>) expressions[2];
        mode = parseResult.tags.getFirst();
        return true;
    }

    @Override
    protected String @Nullable [] get(Event event) {
        RevCommit oldCommit = this.oldCommit.getSingle(event);
        RevCommit newCommit = this.newCommit.getSingle(event);
        Git git = this.git.getSingle(event);
        if (oldCommit == null || git == null) return new String[0];
        try {
            List<DiffEntry> entries = GitDiff.entries(git, oldCommit, newCommit);
            List<String> files = new ArrayList<>();
            for (DiffEntry entry : entries) {
                switch (mode) {
                    case "diff":
                        files.add(entry.getChangeType() == DiffEntry.ChangeType.DELETE
                                ? entry.getOldPath()
                                : entry.getNewPath());
                        break;
                    case "added":
                    case "new":
                        if (entry.getChangeType() == DiffEntry.ChangeType.ADD) files.add(entry.getNewPath());
                        break;
                    case "deleted":
                    case "removed":
                        if (entry.getChangeType() == DiffEntry.ChangeType.DELETE) files.add(entry.getOldPath());
                        break;
                    case "modified":
                    case "changed":
                        if (entry.getChangeType() == DiffEntry.ChangeType.MODIFY) files.add(entry.getNewPath());
                        break;
                    default:
                        return new String[0];
                }
            }
            return files.toArray(new String[0]);
        } catch (Exception e) {
            SkGit.throwError(e);
            return new String[0];
        }
    }

    @Override
    public boolean isSingle() {
        return false;
    }

    @Override
    public Class<? extends String> getReturnType() {
        return String.class;
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return mode + " files between commits";
    }
}