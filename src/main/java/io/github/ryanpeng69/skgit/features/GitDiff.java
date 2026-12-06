package io.github.ryanpeng69.skgit.features;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.FileTreeIterator;
import org.eclipse.jgit.util.io.DisabledOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class GitDiff {
    private GitDiff() {}

    public static List<DiffEntry> entries(Git git, RevCommit oldCommit, RevCommit newCommit) throws IOException {
        try (DiffFormatter formatter = new DiffFormatter(DisabledOutputStream.INSTANCE)) {
            formatter.setRepository(git.getRepository());
            formatter.setDetectRenames(true);
            return scan(git, oldCommit, newCommit, formatter);
        }
    }

    public static List<String> changedFiles(Git git, RevCommit oldCommit, RevCommit newCommit) throws IOException {
        List<String> files = new ArrayList<>();
        for (DiffEntry entry : entries(git, oldCommit, newCommit)) {
            files.add(entry.getChangeType() == DiffEntry.ChangeType.DELETE ? entry.getOldPath() : entry.getNewPath());
        }
        return files;
    }

    public static List<String> createdFiles(Git git, RevCommit oldCommit, RevCommit newCommit) throws IOException {
        List<String> files = new ArrayList<>();
        for (DiffEntry entry : entries(git, oldCommit, newCommit)) {
            if (entry.getChangeType() == DiffEntry.ChangeType.ADD) files.add(entry.getNewPath());
        }
        return files;
    }

    public static String format(Git git, RevCommit oldCommit, RevCommit newCommit) throws IOException {
        return format(git, oldCommit, newCommit, null);
    }

    public static String formatFile(Git git, RevCommit oldCommit, RevCommit newCommit, String path) throws IOException {
        return format(git, oldCommit, newCommit, path);
    }

    private static String format(Git git, RevCommit oldCommit, RevCommit newCommit, String path) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (DiffFormatter formatter = new DiffFormatter(output)) {
            formatter.setRepository(git.getRepository());
            formatter.setDetectRenames(true);
            for (DiffEntry entry : scan(git, oldCommit, newCommit, formatter)) {
                if (path != null && !path.equals(entry.getOldPath()) && !path.equals(entry.getNewPath())) continue;
                formatter.format(entry);
            }
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private static List<DiffEntry> scan(Git git, RevCommit oldCommit, RevCommit newCommit, DiffFormatter formatter) throws IOException {
        if (newCommit != null) return formatter.scan(oldCommit.getTree(), newCommit.getTree());

        try (ObjectReader reader = git.getRepository().newObjectReader()) {
            CanonicalTreeParser oldTree = new CanonicalTreeParser();
            oldTree.reset(reader, oldCommit.getTree());
            return formatter.scan(oldTree, new FileTreeIterator(git.getRepository()));
        }
    }
}