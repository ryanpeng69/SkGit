# SkGit Wiki

Welcome to the **SkGit** wiki! SkGit is a [Skript](https://github.com/SkriptLang/Skript) addon that adds git support to your Minecraft server. No git installation required - suitable for both local host and host providers.

## Requirements

| Requirement | Version |
|:-----------:|:-------:|
| PaperMC | 1.21+ |
| Skript | 2.15+ |
| Java | 21+ |

## Quick Links

- **[Configuration](Configuration)** - Configuring credentials, logging, and error handling
- **[Syntax Comparison](Syntax-Comparison)** - Comparison charts for commonly confused syntaxes (stash, checkout, reset, pull, branches, remotes, git status types)
- **[FAQ & Troubleshooting](FAQ)** - Common issues and solutions

[![SkDocsViewTheDocs](https://skdocs.org/viewdocs.png)](https://skdocs.org/?addon=SkGit)
[![SkriptHubViewTheDocs](https://skripthub.net/static/addon/ViewTheDocsButton.png)](https://skripthub.net/docs/?addon=SkGit)
<a href="https://docs.skunity.com/syntax/search/addon:SkGit">
    <img src="https://docs.skunity.com/skunity/library/Docs/Assets/assets/images/buttons/v2/get-the-syntax-black.png" width=210 alt="description">
</a>

[//]: # ([![Available on Modrinth]&#40;https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg&#41;]&#40;https://modrinth.com/plugin/SkGit&#41;)

---

## Getting Started

### Installation

[//]: # (1. Download from [Modrinth]&#40;https://modrinth.com/plugin/SkGit/versions&#41; or [GitHub]&#40;https://github.com/ryanpeng69/SkGit/releases&#41;)
1. Download from [GitHub](https://github.com/ryanpeng69/SkGit/releases&#41)
2. Place the JAR in your `plugins` folder
3. Restart the server

### Configuration

After first startup, SkGit creates `plugins/SkGit/config.yml` and `plugins/SkGit/credentials.yml`. See [Configuration](Configuration) page for instructions.

### Your First Git Operations

You can get some examples with the command `/skgit examples`

#### Initialize a Repository

```python
# Initialize git in the server root directory
git init

# Or initialize in a specific directory
git init in "plugins/Skript/scripts"
```

#### Clone a Repository

```python
# Clone to server root
git clone "https://github.com/username/repo.git"

# Clone to specific directory
git clone "https://github.com/username/repo.git" to "plugins/MyRepo"
```

#### Basic Workflow

```python
# Initialize a Git Repository
git init

# Add files to INDEX (i.e. staging area) (use directory name to add all files recursively)
{_git} add "plugins/Skript/scripts"

# Commit changes
{_git} commit "Initial commit"

# Add remote
add (git remote named "origin" with uri "https://github.com/username/reponame.git") to remotes of {_git}

# Push to remote
{_git} push
```

> **Note**: JGit does not support fileglobs (e.g., `*.sk`). Use a directory name to add all files in that directory recursively.

#### Using the Last Initialized/Cloned Repository

```python
git init in "my-project"
set {_repo} to last initialized git repository
set {_git} to git of {_repo}
```

---

## Support

- **Issues**: [GitHub Issues](https://github.com/ryanpeng69/SkGit/issues)
- **Documentation**: [SkDocs](https://skdocs.org/docs?addon=SkGit) | [SkriptHub](https://skripthub.net/docs/?addon=SkGit) | [skUnity](https://docs.skunity.com/syntax/search/addon:SkGit)

## License

SkGit is licensed under the [MIT License](https://github.com/ryanpeng69/SkGit/blob/main/LICENSE).

## Continue Reading
- **[Configuration](Configuration)** - Configuring credentials, logging, and error handling
- **[Syntax Comparison](Syntax-Comparison)** - Comparison charts for commonly confused syntaxes (stash, checkout, reset, pull, branches, remotes, git status types)
- **[FAQ & Troubleshooting](FAQ)** - Common issues and solutions