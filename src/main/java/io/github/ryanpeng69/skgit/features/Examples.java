package io.github.ryanpeng69.skgit.features;

import ch.njol.skript.Skript;
import io.github.ryanpeng69.skgit.SkGit;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public enum Examples {
    INIT("scripts/init.sk", "Init", "Automatically initialize the repository if not found, save the git instance in {-git}, and setup remotes."),
    COMMIT_AND_PUSH("scripts/commitpush.sk", "Commit and Push", "Add all changed files, make a commit, and push to remote."),
    LIST_CHANGES("scripts/listchanges.sk", "List Changes", "Show added, removed, and modified files."),
    CHECK_DIFF("scripts/checkdiff.sk", "Check Diff", "Check the difference between two commits.");

    public final String path;
    public final String name;
    public final String description;

    Examples(String path, String name, String description) {
        this.path = path;
        this.name = name;
        this.description = description;
    }

    public String getContent() {
        try (InputStream in = SkGit.getInstance().getResource(path)) {
            if (in == null) return null;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r", "");
        } catch (Exception e) {
            SkGit.throwError(e);
            return null;
        }
    }
    public String save() {
        try (InputStream in = SkGit.getInstance().getResource(path)) {
            if (in == null) return null;
            Path to = Skript.getInstance().getScriptsFolder().toPath().resolve("skgit/").resolve(Path.of(path).getFileName());
            if (!Files.exists(to.getParent())) {
                Files.createDirectories(to.getParent());
            }
            Files.copy(in, to, StandardCopyOption.REPLACE_EXISTING);
            return to.toFile().getPath();
        } catch (Exception e) {
            SkGit.throwError(e);
            return null;
        }
    }

    public static Examples getExample(String name) {
        if (name.isEmpty()) return null;
        for (Examples e : Examples.values()) {
            if (e.name.equals(name)) return e;
        }
        return null;
    }
}