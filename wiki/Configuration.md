# Configuration

Complete reference for SkGit configuration files.

## Main Config (`config.yml`)

Located at `plugins/SkGit/config.yml`

```yaml
# Path to credentials file (relative to server root or absolute)
credentials_path: "plugins/SkGit/credentials.yml"
log:
   # Whether to log actions such as commit, push, add, rm, etc.
   actions: true
send_error:
  console: true
  ops: true
send_warning:
   console: true
   ops: true
   warnings:
      # File could not be found (`credentials.yml`, `git add`, and `git remove`
      file_missing: true
      # Credentials is invalid (name and password are empty)
      credentials: true
```

### Configuration Options

| Path | Type | Default | Description |
|------|------|---------|-------------|
| `credentials_path` | String | `plugins/SkGit/credentials.yml` | Path to credentials YAML file |
| `log.actions` | Boolean | `true` | Log all git operations to console |
| `send_error.console` | Boolean | `true` | Print errors to server console |
| `send_error.ops` | Boolean | `true` | Broadcast errors to operators |
| `send_warning.warnings.file_missing` | Boolean | `true` | Warn when credentials file missing |
| `send_warning.warnings.credentials` | Boolean | `true` | Warn when credentials not set |

### Reloading Configuration

Use the command to reload config without restart:
```
/skgit reload
```

This reloads both `config.yml` and `credentials.yml`.

---

## Credentials Config (`credentials.yml`)

Authentication is needed for actions such as fetch, pull, and push.

### GitHub

#### 1. How to get your token:
1. Navigate to [Personal Access Tokens](https://github.com/settings/personal-access-tokens).
2. Click on `Generate new token`.
   <img width="921" height="316" alt="Personal Access Tokens" src="https://github.com/user-attachments/assets/ac2ccef7-0550-475c-aca2-f3d9fc06b1d9" />

3. Choose a name for it and select the permission you want.
4. Click on `Generate token`.

#### 2. How to use your token:
1. Open `plugins/SkGit/credentials.yml`.
2. Paste your token to the **name** field.
3. Run command `/skgit reload`.

### GitLab
1. Open `plugins/SkGit/credentials.yml`.
2. Type your username in the **name** field.
3. Type your password in the **password** field.
4. Run command `/skgit reload`.

---

## Security Best Practices

1. **Never commit credentials.yml to git** - Add to `.gitignore`
2. **Use Personal Access Tokens**, not passwords
3. **Use minimal scopes** - `repo` for private repos, `public_repo` for public only
4. **Rotate tokens periodically** - GitHub allows token expiration dates
5. **Restrict file permissions** - `chmod 600 credentials.yml`
6. **Use separate tokens per server** - Easier to revoke if compromised

---

## Troubleshooting Configuration

### "Could not find credentials.yml"
- Run `/skgit reload` to auto-create the file
- Check `credentials_path` in config.yml points to correct location
- Ensure server has write permissions to the directory

### "Credentials was not set"
- Edit `credentials.yml` with valid username and token
- Ensure no extra spaces or quotes around values
- Run `/skgit reload` after editing

### "Failed to read credentials file"
- Check file encoding (must be UTF-8)
- Ensure YAML syntax is valid (no tabs, proper indentation)
- Verify file permissions allow reading

### Authentication Failures
- Verify token has `repo` scope
- Check token hasn't expired
- For organizations: ensure token has access to the org
- Try with a fresh token

---

## Other Pages

* [Home](Home)
* [Configuration](Configuration)
* [Syntax Comparison](Syntax-Comparison)
* [FAQ & Troubleshooting](FAQ)