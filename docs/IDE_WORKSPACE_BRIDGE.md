# Eclipse ↔ VS Code workspace bridge

**Status:** setup tooling and repository map; the separate project branches remain independent Draft PRs.

## Why this bridge exists

The repository is a collection of related projects, not yet one fully integrated application. The active development work is split across feature branches:

| Workspace folder | Remote branch | Existing review |
|---|---|---|
| BoulderDash WorldSnapshot | **feature/boulderdash-worldsnapshot-exporter-2026-12-01** | [PR #138](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/138) |
| Infinity Canvas BoulderDash | **feature/infinity-canvas-boulderdash-grid-view-2026-12-01** | [PR #141](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/141) |
| Forecast Ledger Backtest | **feature/rolling-origin-backtest-2026-12-06** | [PR #218](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/218), stacked on [#216](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/216) |
| Causal Engine and Canvas | **feature/infinity-canvas-causal-graph-2026-12-03** | [PR #177](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/pull/177), stacked on #175/#174/#173/#172 |

The main checkout also contains the Matrixgame Java core, Python formula package, and LUMINI compiler. The worktrees below let the IDE show those lines of work side by side without pretending they have already been merged or share one build.

## 1. Requirements

- Windows PowerShell 5.1 or newer.
- Git with **git worktree** support.
- JDK 17 or newer on PATH (**java -version** and **javac -version**).
- Visual Studio Code with the **Extension Pack for Java**; Python extensions are recommended for the Python projects.

The setup script verifies that **origin** points to this repository, then reads the selected branches from the repository's public HTTPS URL with interactive credential helpers disabled for that read-only fetch. It does not need to launch a browser login merely to download public source. Future pushes still require the account's normal GitHub write authentication; credentials are never bypassed or stored by the script. It does not require a paid plugin or a separate cloud service.

## 2. Create the connected VS Code workspace

From the root of your local Matrixgame clone, run:

~~~powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\dev\Connect-MatrixgameWorkspace.ps1
~~~

The script creates a sibling folder named **Matrixgame-Workspaces** and adds separate Git worktrees for the four branches above. It then generates:

**Matrixgame-Collective-Workspace.code-workspace**

The script is deliberately non-destructive:

- It never resets, cleans, deletes, or merges a branch.
- An existing destination is kept unchanged if it is already a worktree of this repository.
- If a destination exists but is not the expected worktree, the script stops rather than overwriting it.
- Each worktree has its own branch and working tree; commits remain on that branch.

Open the generated workspace from VS Code with **File → Open Workspace from File** if it did not open automatically. Accept the extension recommendations. The Java extension pack supports Maven, Eclipse and Gradle Java project models through the Java language server.

## Permission and login behaviour

- Fetching public source code is anonymous and non-interactive in the setup script; it should not open a GitHub sign-in page.
- Pushing commits is a separate write action and may require GitHub authentication.
- Do not paste passwords, personal access tokens, or recovery codes into chat, terminal transcripts, issues, or source files.
- If an IDE agent asks for permission, check the exact action and resource. A remembered grant should be limited to a project, tool, action class, and session where possible; secrets, account changes, external writes, and destructive operations remain explicit.

## Mistral Vibe permissions without repeated routine prompts

The repository includes a reviewed project-level profile in **.vibe/config.toml**:

- **smart-approve** is the default policy: routine safe calls can run without repetitive prompts; risky or ambiguous calls still ask.
- Ordinary repository file reads are always allowed.
- Sensitive-file protections such as **.env** and **.envrc** remain active.
- Access outside the working directory still asks.
- File edits and shell commands are not globally auto-approved.

Mistral Vibe requires a one-time **Trust folder** decision before it loads project-level configuration. Review **.vibe/config.toml** and **.vibe/README.md**, then trust the repository in Vibe. If the folder is not trusted, the project profile is ignored and the user-level settings apply.

This reduces routine friction; it is not blanket approval or a sandbox. **Always allow** is not a storage setting: disk capacity does not grant application permissions. A repeated prompt can also mean the target path, command, working directory, or risk scope changed.

Official references:
- [Mistral Vibe — safety, approvals and permissions](https://docs.mistral.ai/vibe/code/safety-approvals-permissions)
- [Mistral Vibe — configuration reference](https://docs.mistral.ai/vibe/code/cli/configuration-reference)
- [VS Code — manage agent approvals](https://code.visualstudio.com/docs/agents/run/approvals)

## 1.1 First Windows clone

The public repository intentionally retains historical research and chat-export material. At least 39 tracked paths contain characters that Windows cannot represent in filenames (for example *, :, ?, < or |). A normal checkout can therefore fail before the IDE setup starts.

Use a no-checkout clone and materialize only the small bootstrap set. In PowerShell:

~~~powershell
$repositoryUrl = "https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit.git"
$bootstrapBranch = "feature/ide-workspace-bridge-2026-12-07"
$localBootstrapBranch = "workspace/ide-workspace-bridge-bootstrap"

git clone --filter=blob:none --no-checkout $repositoryUrl Matrixgame
if ($LASTEXITCODE -ne 0) { throw "Git clone failed." }
Set-Location Matrixgame

$refspec = "refs/heads/$bootstrapBranch" + ":refs/remotes/origin/$bootstrapBranch"
git fetch --no-tags --depth=1 --filter=blob:none origin $refspec
if ($LASTEXITCODE -ne 0) { throw "Fetching the workspace bootstrap branch failed." }

$commit = (& git rev-parse "refs/remotes/origin/$bootstrapBranch").Trim()
if ($LASTEXITCODE -ne 0) { throw "Resolving the bootstrap commit failed." }
git update-ref "refs/heads/$localBootstrapBranch" $commit
if ($LASTEXITCODE -ne 0) { throw "Creating the local bootstrap branch failed." }
git symbolic-ref HEAD "refs/heads/$localBootstrapBranch"
if ($LASTEXITCODE -ne 0) { throw "Setting the bootstrap HEAD failed." }

$bootstrapFiles = @(
    ".gitignore",
    ".github/workflows/ide-workspace-bridge.yml",
    ".vibe/README.md",
    ".vibe/config.toml",
    ".vscode/extensions.json",
    ".vscode/tasks.json",
    "docs/IDE_WORKSPACE_BRIDGE.md",
    "scripts/dev/Connect-MatrixgameWorkspace.ps1",
    "scripts/dev/Test-BoulderDashWorldSnapshot.ps1",
    "scripts/dev/Test-Connect-MatrixgameWorkspace.ps1"
)
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
foreach ($relativePath in $bootstrapFiles) {
    $destination = Join-Path $PWD ($relativePath.Replace("/", [System.IO.Path]::DirectorySeparatorChar))
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destination) | Out-Null
    $objectSpec = $commit + ":" + $relativePath
    $lines = & git show $objectSpec
    if ($LASTEXITCODE -ne 0) { throw "Could not read $relativePath from Git." }
    $content = ($lines -join [Environment]::NewLine) + [Environment]::NewLine
    [System.IO.File]::WriteAllText($destination, $content, $utf8NoBom)
}

Set-ExecutionPolicy -Scope Process Bypass
.\scripts\dev\Connect-MatrixgameWorkspace.ps1
~~~

Do not run git switch or a normal full-tree checkout in the bootstrap folder. The connector creates separate project worktrees and materializes only their listed paths. The original public archive remains unchanged.

## 1.2 Windows-compatible project worktrees

The connector uses **non-cone sparse-checkout** for the bootstrap checkout and each linked project. It configures the project's sparse patterns, then runs `git -c core.protectNTFS=false read-tree HEAD` **without `-u`** to populate the full index without creating historical archive files on disk. The NTFS override is a one-command option for index-only plumbing; it is not saved in repository or worktree configuration and is not used for checkout. The connector then marks excluded entries using a NUL-delimited raw-byte path stream, verifies index cardinality and `skip-worktree` tags with `git ls-files -t -z`, and only then runs `checkout-index` with Git's normal NTFS protections active. This keeps invalid Windows filenames in Git's index/history without materializing them on the Windows filesystem. On a mismatch, the script reports the full index-flag distribution and representative non-sparse paths, then stops safely. Only explicitly listed source, test, schema, documentation and workflow paths are checked out. The bootstrap checkout has its own small path list; each project worktree uses the corresponding manifest in the setup script.

The historical archive remains public and unchanged in GitHub; it is simply not materialized inside unrelated local project worktrees. Cone mode is deliberately disabled because it may include unrelated files at the repository root.

Existing worktrees with a different sparse-checkout configuration are not rewritten automatically. The script stops and reports the mismatch so local work is not silently discarded.

## 2.1 Verify the workspace bridge on Windows

After the first setup, or after changing the setup scripts, run the repeatable smoke test from the repository root:

~~~powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\dev\Test-Connect-MatrixgameWorkspace.ps1
~~~

The test runs the bootstrap twice with the SkipOpen option, then verifies the generated five-folder workspace, the four registered sparse worktrees, their dedicated local branches, matching upstreams, project-specific sparse paths, materialized files, clean tracked worktrees, and repository-local Git excludes shared by the linked worktrees. It deliberately does not remove existing worktrees or inspect unrelated folders. The same test runs in the Windows GitHub Actions workflow ide-workspace-bridge.yml.

A successful headless setup test does not prove that VS Code, Eclipse, Java extensions, or Mistral Vibe launch correctly on an individual desktop. Those remain manual GUI checks.

## 3. Run the BoulderDash regression suites

The current BoulderDash WorldSnapshot branch has a phase-specific Java 17 CI workflow. Its source layout is not fully covered by the repository-root Maven POM: the BoulderDash application, editor and tests are compiled explicitly by the workflow.

A matching local PowerShell script is provided:

~~~powershell
.\scripts\dev\Test-BoulderDashWorldSnapshot.ps1
~~~

It compiles the BoulderDash source set with **javac --release 17** and runs the same five headless regression suites as the WorldSnapshot workflow. It requires the worktree created in step 2.

This is a local headless regression check. It does not replace a manual Swing GUI check on Windows.

## 4. Keep Eclipse as the Java authoring workspace

The same worktree directories can be imported into the existing Eclipse workspace:

1. Import the main checkout through **File → Import → Maven → Existing Maven Projects** and select the main repository root.
2. Add the BoulderDash worktree as a separate Java project. Use its folder as the project location and set the JRE to Java 17 or newer. Add **src/boulderdash** and **tests/boulderdash** as source folders; the root-level **MatrixgameBoulderDash.java** is part of the CI compile set.
3. Keep the Forecast Ledger and Causal Engine branches as separate projects until their build metadata and dependency boundaries are explicitly unified.
4. The Infinity Canvas worktree is a JavaScript project; it can be edited in VS Code alongside the Java worktrees.

The setup script adds **.project**, **.classpath**, and **.settings/** to the local Git exclude file, so generated Eclipse metadata are ignored in every linked worktree without being committed. The root .gitignore also covers the main checkout. Do not copy one worktree's generated classpath into another branch.

## 5. Important build boundary

The root **pom.xml** currently configures Java source/target 11 for the root Maven module. It does not automatically compile the root-level BoulderDash entry point, **src/boulderdash**, or **tests/boulderdash**. Those files are covered by the dedicated BoulderDash Java 17 workflow and local script instead.

Likewise, the Canvas adapter, Forecast Ledger, and Causal Engine are separate reviewed increments. A multi-root workspace makes them visible together; it does not make them one runtime or prove that their contracts are integrated. Keep the evidence labels explicit:

- **IMPLEMENTED:** source exists on a branch.
- **TESTED:** a specified automated workflow or local test passed.
- **MANUALLY VERIFIED:** a person ran and inspected the desktop/browser application.
- **INTEGRATED:** the change is merged and its consuming project actually uses it.

## 6. Visual Studio versus Visual Studio Code

For this Java/Python/JavaScript repository, use **Visual Studio Code** rather than assuming the full Visual Studio IDE has Eclipse-like Java project support. VS Code's Java support is supplied by its Java extensions, including language support, debugger, test runner, Maven support and project manager.

Official Microsoft guidance:

- [Java in Visual Studio Code](https://code.visualstudio.com/docs/languages/java)
- [Managing Java Projects in VS Code](https://code.visualstudio.com/docs/java/java-project)
- [Java build tools in VS Code](https://code.visualstudio.com/docs/java/java-build)

## 7. Rollback

Removing the multi-root workspace file does not affect source code. To remove an individual worktree later, first ensure it contains no uncommitted changes, then use **git worktree remove <path>**. Do not delete the worktree directory manually while Git still has it registered.
