# FAQ & Troubleshooting

Frequently asked questions and common solutions.

## General Questions

### What is SkGit?
SkGit is a Skript addon that provides Git version control functionality directly in Minecraft. It uses JGit (Java Git library) so no Git installation is required on the server.

### What Minecraft versions are supported?
- **Minimum**: PaperMC 1.21.7 (required for dialog features)
- **Tested**: 1.21.11, 26.3
- **Java**: 21+

### What Skript version is required?
Skript 2.15+ (For SKR to work)

### Where can I download SkGit?
- [Modrinth](https://modrinth.com/plugin/SkGit/versions)
- [GitHub](https://github.com/ryanpeng69/SkGit/releases)

---

## Installation Issues

### "Could not load SkGit" / "Class not found"
**Cause**: Missing dependencies or wrong Java version.
**Solution**:
1. Ensure you're using **PaperMC** (not Spigot, Bukkit, or vanilla)
2. Use **Java 21+**
3. Ensure **Skript 2.15+** is installed
4. Check console for specific error messages

### Plugin doesn't create config.yml
**Cause**: The server didn't restart or filesystem issue.
**Solution**:
1. Make sure you restarted the server after install
2. Ensure server has write access to `plugins/SkGit/`
3. Run `/skgit reload` to force config creation
4. Check console for error messages on startup

---

## Credentials & Authentication

### "Credentials was not set"
**Cause**: `credentials.yml` exists but username/password are empty.
**Solution**: see [Configuration](Configuration)

### "Authentication failed" / "Invalid credentials"
**Cause**: Wrong username, expired token, or insufficient permissions.
**Solution**:
1. Verify token at [GitHub Settings → Tokens](https://github.com/settings/tokens)
2. Ensure token has **`repo`** scope (full repo access)
3. Check token hasn't expired
4. For organizations: ensure token has org access (request org approval if needed)

### "Could not find credentials.yml"
**Cause**: Config points to wrong path or file was deleted.
**Solution**:
1. Run `/skgit reload` - auto-creates default credentials.yml
2. Check `credentials_path` in `config.yml`
3. Ensure server can read/write the path

### Can I use SSH keys instead of HTTPS tokens?
**No.** SkGit currently only supports HTTPS authentication via Personal Access Token. SSH key authentication is not implemented.

Use HTTPS URLs: `https://github.com/user/repo.git` with a PAT in credentials.yml. (see [Configuration](Configuration))

### Can I use environment variables for credentials?
**No.** Credentials must be stored in `credentials.yml`. Environment variable substitution is not supported. The file is read directly without parsing for `${ENV_VAR}` patterns.

### How do I use a Personal Access Token (PAT)?
1. Go to [GitHub → Settings → Developer Settings → Personal Access Tokens → Tokens (classic)](https://github.com/settings/tokens)
2. Click "Generate new token (classic)"
3. Name it (e.g., "SkGit Server")
4. Select **`repo`** scope (check all repo boxes)
5. Set expiration (recommended: 90 days)
6. Copy token (starts with `ghp_`)
7. Paste into `credentials.yml` as `password`

---

## Git Operations

### "Failed to push" / "Rejected" / "Non-fast-forward"
**Cause**: Remote has commits you don't have locally.
**Solution**:
```python
# Pull first, then push
{_git} pull
{_git} push

# Or force push (CAREFUL - overwrites remote!)
{_git} force push
```

### "Merge conflict" / "Conflicting files"
**Cause**: Local and remote changes conflict.
**Solution**:
1. Check conflicts: `send conflicting files of {_git}`
2. Resolve manually in files
3. `{_git} add all` resolved files
4. `{_git} commit "commit-msg"` to complete merge

### "Directory not empty" when cloning
**Cause**: Target directory exists and has files.
**Solution**:
```python
# Clone to new/empty directory
git clone "https://github.com/username/repo.git" to "new-empty-folder"

# Empty the folder first then clone
git clone "https://github.com/username/repo.git" to "existing-folder"
```

### I did `git pull` without committing my changes - can I restore my lost files?
**Cause**: You had uncommitted local changes and ran `git pull`. If the pull brought in changes that conflict with your uncommitted work, Git/JGit may have overwritten or lost your local changes. This is why you should **always commit or stash before pulling**.

**Solution**: Try these recovery methods in order:

1. **Check `missing files` and `untracked files`** - your changes might be there:
   ```python
   send missing files of {_git}
   send untracked files of {_git}
   ```

2. **Use native git `reflog`** (requires git CLI installed on server):
   ```bash
   # Run in the repository directory
   git reflog
   git checkout HEAD@{1} -- <file-path>
   ```
**Prevention - Always do this before pulling:**
```python
# Option 1: Commit your work
{_git} add "your-files"
{_git} commit "save before pull"
{_git} pull

# Option 2: Stash your work
{_git} stash
{_git} pull
{_git} stash apply
```

> **WARNING**: `git pull` with uncommitted changes is risky. JGit's merge behavior may differ from native git. Always commit or stash first.

### How do I see commit history?
```python
send commits of {_repo}
```

---

## Getting Help

1. Check this FAQ
2. Check if you miss something
3. Search [GitHub Issues](https://github.com/ryanpeng69/SkGit/issues)
4. Try latest version
5. Post on [GitHub Issues](https://github.com/ryanpeng69/SkGit/issues):
   - Skript Information (`/sk info`)
   - Error Stack Trace
   - Steps to reproduce

---

## Other Pages

* [Home](Home)
* [Configuration](Configuration)
* [Syntax Comparison](Syntax-Comparison)
* [FAQ & Troubleshooting](FAQ)