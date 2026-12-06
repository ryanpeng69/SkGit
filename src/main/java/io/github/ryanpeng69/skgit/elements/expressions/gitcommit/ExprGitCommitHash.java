package io.github.ryanpeng69.skgit.elements.expressions.gitcommit;

import ch.njol.skript.expressions.base.SimplePropertyExpression;
import com.github.shanebeee.skr.Registration;
import org.eclipse.jgit.revwalk.RevCommit;

public class ExprGitCommitHash extends SimplePropertyExpression<RevCommit, String> {

    public static void register(Registration reg) {
        reg.newPropertyExpression(ExprGitCommitHash.class, String.class, "[commit] (sha|hash|id)", "gitcommit")
                .name("Commit - Hash")
                .description("Gets the unique hash of a commit.")
                .examples("send hash of {_commit}")
                .since("1.1.0")
                .register();
    }

    @Override
    public String convert(RevCommit commit) {
        if (commit == null) return null;
        return commit.getId().getName();
    }

    @Override
    public boolean isSingle() {
        return true;
    }

    @Override
    public Class<String> getReturnType() {
        return String.class;
    }

    @Override
    public String getPropertyName() {
        return "commit hash";
    }
}
