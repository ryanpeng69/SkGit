# Syntax Comparison

Comparison charts for SkGit syntaxes that are often confused.

---

## Stash Operations Comparison

| Operation | Syntax | Effect | Use Case |
|-----------|--------|--------|----------|
| **Save (push)** | `git stash` or `git stash save` | Saves uncommitted changes to stash stack | Save WIP before switching branches |
| **Apply** | `git stash apply` | Restores latest stash, keeps stash in stack | Continue work on same changes later |
| **Drop** | `git stash drop` | Removes latest stash from stack | Clean up old stashes |

---

## Checkout Operations Comparison

| Operation | Syntax | Effect | Use Case |
|-----------|--------|--------|----------|
| **Switch branch** | `git checkout to branch "main"` | Moves HEAD to existing branch | Change active branch |
| **Create & switch** | `git checkout -b "feature"` or `git checkout and create branch "feature"` | Creates new branch from HEAD and switches | Start new feature |
| **Restore files** | `git checkout files "file.txt" and "other.txt"` | Discards local changes, restores from HEAD | Undo uncommitted changes to specific files |

> **Note**: Branch creation can also be done via the `branches` expression changer: `add "feature" to branches of {_git}`. The `checkout -b` syntax combines creation + switch in one step.

---

## Reset Modes Comparison

| Mode | Syntax | HEAD | Staging Area | Working Directory | Use Case |
|------|--------|------|--------------|-------------------|----------|
| **soft** | `{_git} reset with mode soft` | Moves | Unchanged | Unchanged | Re-commit with different message |
| **mixed** | `{_git} reset with mode mixed` (default) | Moves | Cleared | Unchanged | Unstage but keep changes |
| **hard** | `{_git} reset with mode hard` | Moves | Cleared | Overwritten | **Discard all changes** |

> **WARNING**: `hard` reset permanently discards uncommitted changes in working directory.

---

## Pull Strategies Comparison

| Strategy            | Syntax                                            | Behavior                     | Conflict Resolution        |
|---------------------|---------------------------------------------------|------------------------------|----------------------------|
| **merge** (default) | `{_git} pull` | Creates merge commit         | Throws error on conflict   |
| **rebase**          | `{_git} pull rebase`          | Replays local commits on top | Throws error on conflict   |
| **ours**            | `{_git} pull with strategy ours`               | Keeps local changes          | Auto-resolves: keep local  |
| **theirs**          | `{_git} pull with strategy theirs`             | Keeps remote changes         | Auto-resolves: keep remote |

> **WARNING**: Pulling may cause you to lose files. Always commit work before pull.

---

## Repository/Git Expressions Comparison

| Expression | Syntax | Returns | Use Case |
|------------|--------|---------|----------|
| **Repository at path** | `repository at "path"` | Repository at specific path | When you know the exact path |
| **Repository at root** | `repository at root` | Repository at server root | Quick access to root repo |
| **Last initialized** | `last initialized git repository` | Most recent `git init`/`git clone` result | After running `git init` or `git clone` |
| **Git Instance** | `[the] git [instance] of %gitrepository%` | The git instance of a repository. (type: git) | Doing operations such as commit and remote |

> **Note**: A `repository` type only holds the HEAD, other information and operations are done on a `git` type.

---

## Branches Expression Operations Comparison

| Operation | Syntax | Effect | Note |
|-----------|--------|--------|------|
| **Get all branches** | `branches of {_git}` | Returns list of branch names | Local + remote branches |
| **Create branch** | `add "branch-name" to branches of {_git}` | Creates new branch at HEAD | Does NOT switch to it |
| **Delete branch** | `remove "branch-name" from branches of {_git}` | Deletes local branch | Fails if not merged|

> **Note**: To create and switch in one step, use `git checkout -b "branch-name"`. The branches expression only manages branch references.

---

## Remotes Expression Operations Comparison

| Operation | Syntax | Effect | Note |
|-----------|--------|--------|------|
| **Get all remotes** | `remotes of {_git}` | Returns list of remote names | Shows name + URL |
| **Add remote** | `add git remote named "origin" with uri "https://..." to remotes of {_git}` | Adds new remote | Required for push/pull/fetch |
| **Remove remote** | `remove "origin" from remotes of {_git}` | Removes remote | Does not delete remote repo |

---

## Git Status Types Comparison Chart

Each expression identifies a different kind of file change or Git state:

| Status Expression | What happened to the file | Git state | Included in next commit? |
|-------------------|--------------------------|------------|--------------------------|
| `added files of {_git}` | A **new file** was created and staged | Staging Area (Index) | Yes — adds the new file |
| `changed files of {_git}` | A **tracked file was edited** and the edit was staged | Staging Area (Index) | Yes — records the edit |
| `removed files of {_git}` | A **tracked file was deleted** and the deletion was staged | Staging Area (Index) | Yes — records the deletion |
| `missing files of {_git}` | A **tracked file was deleted from disk**, but the deletion was not staged | Working Directory | No — stage the deletion first |
| `untracked files of {_git}` | A **new file exists**, but has not been staged | Working Directory | No — add the file first |
| `conflicting files of {_git}` | A file has **unresolved merge-conflict changes** | Unmerged | No — resolve and stage the file first |
| `ignored files of {_git}` | A file is excluded by ignore rules, such as `.gitignore` | Working Directory | No — ignored files are not included by normal staging |

> **Note**: `added` means a new file staged for commit; `untracked` means a new file not staged yet. `removed` is a staged deletion; `missing` is a deletion that has not been staged. `{_git} add all` stages new, edited, and deleted files; ignored files remain excluded.

### Quick Reference: Staged vs Unstaged

| Category | Expressions | Stage |
|----------|-------------|-------|
| **Staged (in Index)** | `added files`, `changed files`, `removed files` | Ready to commit |
| **Unstaged (Working Dir)** | `missing files`, `conflicting files`, `untracked files`, `ignored files` | Not in next commit |

### Common Workflow

```python
# After making changes:
{_git} add all
# Now: added/changed/removed files of {_git} show staged changes

# If you delete a file manually (not via git remove):
# missing files of {_git} will show it

# If you create a new file without git add:
# untracked files of {_git} will show it

# Check everything at once:
if {_git} is clean:
    send "Nothing to commit"
else:
    send "Staged: %added files of {_git}%, %changed files of {_git}%, %removed files of {_git}%"
    send "Unstaged: %missing files of {_git}%, %untracked files of {_git}%"
```

---

## Comparing Commit Diffs

Use the commits expression to select two snapshots, then inspect either the changed paths or the full unified patch:

```skript
set {_commits::*} to commits of {_git}
set {_new} to {_commits::1}
set {_old} to {_commits::2}
set {_files::*} to changed files between {_old} and {_new} in {_git}
set {_created::*} to created files between {_old} and {_new} in {_git}
set {_patch} to diff between {_old} and {_new} in {_git}
set {_file patch} to diff between {_old} and {_new} in {_git} for file "src/Main.java"
```

The changed-files expression reports renamed files using their new path and deleted files using their old path. Use `created files between ...` (or `added files between ...`) to list only files added in the newer commit; renames are excluded. The file-specific diff matches either side of a rename and returns an empty patch if the selected path has no changes. If the newer commit value is null, these comparisons use the working tree instead, including staged and unstaged changes.

---

## Other Pages

* [Home](Home)
* [Configuration](Configuration)
* [Syntax Comparison](Syntax-Comparison)
* [FAQ & Troubleshooting](FAQ)