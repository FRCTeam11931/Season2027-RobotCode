# FRC Team 11931 — 2027 Season Robot Code

Robot code for **FRC Team 11931** for the 2027 FIRST Robotics Competition season.
Written in **Java** using **WPILib**.

> Team organization: https://github.com/FRCTeam11931
> This repository: https://github.com/FRCTeam11931/Season2027-RobotCode

---

## Table of Contents

1. [How this repository works](#how-this-repository-works)
2. [One-time setup (do this once per computer)](#one-time-setup-do-this-once-per-computer)
3. [Getting the code: fork and clone](#getting-the-code-fork-and-clone)
4. [Everyday workflow](#everyday-workflow)
5. [Writing good pull request titles (this makes our version numbers)](#writing-good-pull-request-titles)
6. [Tests: how we keep `main` from breaking](#tests-how-we-keep-main-from-breaking)
7. [Building and deploying to the robot](#building-and-deploying-to-the-robot)
8. [Version history and releases](#version-history-and-releases)
9. [Rules for students](#rules-for-students)
10. [Troubleshooting](#troubleshooting)
11. [For coaches and mentors](#for-coaches-and-mentors)

---

## How this repository works

- The **`main` branch** is the "official" code — the code that goes on the competition robot.
- **Nobody pushes directly to `main`.** All changes go through a **Pull Request (PR)**
  (coaches can override only in an emergency).
- A coach or programming lead **reviews and approves** every PR before it is merged.
- Every time a PR is merged, GitHub **automatically records the change** in the version history
  and prepares the next numbered release (v1.0.0, v1.1.0, ...). See [Version history](#version-history-and-releases).

```
 Your fork (your copy)                       Team repo (FRCTeam11931)
 ┌─────────────────────┐   Pull Request     ┌──────────────────────────┐
 │ my-feature branch   │ ─────────────────► │ main  (protected)        │
 └─────────────────────┘   coach approves   └──────────────────────────┘
          ▲                                              │
          └──────────── sync fork (get latest) ──────────┘
```

---

## One-time setup (do this once per computer)

1. **Create a GitHub account** at https://github.com/signup (use a name your coaches will recognize,
   e.g. `jsmith-11931`). Send your username to a coach so you can be added to the team organization.
2. **Accept the invitation** — you'll get an email from GitHub inviting you to `FRCTeam11931`. Click **Join**.
3. **Install the WPILib suite** for the 2027 season from
   https://docs.wpilib.org/en/stable/docs/zero-to-robot/step-2/wpilib-setup.html
   This installs **WPILib VS Code**, Java, and all the robot tools. Use *WPILib VS Code*, not regular VS Code.
4. **Install Git** from https://git-scm.com/downloads (accept the default options).
5. **Tell Git who you are.** Open a terminal (in WPILib VS Code: *Terminal → New Terminal*) and run:
   ```bash
   git config --global user.name "Your Name"
   git config --global user.email "the-email-on-your-github-account@example.com"
   ```
6. *(Optional but easier)* Install **GitHub Desktop** from https://desktop.github.com if you prefer
   buttons over typing commands. Every step below works in either.

---

## Getting the code: fork and clone

### 1. Fork the team repository (make your own copy on GitHub)

1. Go to https://github.com/FRCTeam11931/Season2027-RobotCode
2. Click **Fork** (top-right) → **Create fork**.
3. You now have `https://github.com/YOUR-USERNAME/Season2027-RobotCode`.

### 2. Clone your fork (download it to your computer)

```bash
git clone https://github.com/YOUR-USERNAME/Season2027-RobotCode.git
cd Season2027-RobotCode
```

### 3. Connect your copy to the team repository

This lets you pull in other people's changes later.

```bash
git remote add upstream https://github.com/FRCTeam11931/Season2027-RobotCode.git
git remote -v
```

You should see `origin` (your fork) and `upstream` (the team repo).

### 4. Open it in WPILib VS Code

*File → Open Folder…* → choose the `Season2027-RobotCode` folder.

> **Students with write access:** if a coach has given you write access to the team repo,
> you may skip forking and clone the team repo directly. You still must work on a branch and open a PR —
> `main` is protected.

---

## Everyday workflow

Do this **every time** you work on the code.

### Step 1 — Get the latest code

```bash
git checkout main
git pull upstream main
git push origin main
```

(On GitHub you can also click **Sync fork** on your fork's page.)

### Step 2 — Make a branch for your task

Name it after what you're doing, using lowercase and dashes:

```bash
git checkout -b add-intake-subsystem
```

Good names: `fix-drive-inversion`, `add-auto-two-piece`, `tune-shooter-pid`.

### Step 3 — Write code, build, and test

Build often (*WPILib menu → Build Robot Code*, or `./gradlew build`). Don't open a PR for code that doesn't build.

### Step 4 — Commit your work (save a snapshot)

```bash
git add .
git commit -m "feat: add intake subsystem with roller motor"
```

Commit small and often. Each commit message should say **what** changed.

### Step 5 — Push your branch to your fork

```bash
git push origin add-intake-subsystem
```

### Step 6 — Open a Pull Request

1. Go to your fork on GitHub. You'll see a yellow banner: **Compare & pull request** — click it.
2. Make sure it says: `base repository: FRCTeam11931/Season2027-RobotCode` `base: main`
   ← `head repository: YOUR-USERNAME/Season2027-RobotCode` `compare: add-intake-subsystem`.
3. Write a **title** using the format in the next section (this is important!).
4. Fill out the description template (what changed, how you tested it).
5. Click **Create pull request**.

### Step 7 — Review

- Automatic checks will run (build check and title check). Fix anything that shows a red ❌.
- A coach or lead will review. If they request changes, make them on the **same branch**, commit,
  and `git push` again — the PR updates automatically.
- Once approved, a coach merges it. 🎉

### Step 8 — Clean up

```bash
git checkout main
git pull upstream main
git branch -d add-intake-subsystem
```

---

## Writing good pull request titles

Our version numbers and change log are **generated automatically from PR titles**, so titles must start
with a type. The format is:

```
type: short description of the change
```

| Type        | Use it when you...                                  | Version effect      |
|-------------|-----------------------------------------------------|---------------------|
| `feat:`     | add a new feature (new subsystem, new auto, etc.)   | minor: 1.**2**.0    |
| `fix:`      | fix a bug                                           | patch: 1.1.**1**    |
| `tune:`     | change constants / PID values / speeds              | patch               |
| `docs:`     | change only documentation or comments               | none                |
| `refactor:` | reorganize code without changing behavior           | none                |
| `test:`     | add or change tests                                 | none                |
| `chore:`    | update build files, dependencies, vendor libraries  | none                |

**Examples**

- ✅ `feat: add two-piece autonomous from center`
- ✅ `fix: invert right-side drive motors`
- ✅ `tune: raise arm PID kP to 0.08`
- ❌ `stuff` ❌ `Update RobotContainer.java` ❌ `fixed it`

A breaking change (for example, a total rewrite of controls) uses `feat!:` and bumps the major version (**2**.0.0) —
check with a coach first.

---

## Tests: how we keep `main` from breaking

Every pull request runs the **Build** check on GitHub. It compiles the code **and runs all the tests**.
If anything fails, the PR shows a red ❌ and **cannot be merged** until it's fixed.

The tests that run on every PR:

| Test | What it catches | File |
|---|---|---|
| **Robot startup (smoke) test** | Starts the whole robot in the simulator and runs Disabled → Auto → Teleop → Test for a few seconds each. Fails if the robot would **crash** (a `null` subsystem, a broken command in `RobotContainer`, two devices on the same port), or if an auto uses a **named command** that isn't registered in `RobotContainer`. | `src/test/java/frc/robot/RobotStartupTest.java` |
| **Constants checks** | Typos in `Constants.java`: duplicate or out-of-range CAN IDs, inches typed instead of meters, degrees typed instead of radians, a max speed faster than the wheels can go, unsafe current limits. | `src/test/java/frc/robot/ConstantsTest.java` |
| **Swerve drive tests** | Drives the real `DriveSubsystem` in simulation and checks every wheel's commanded angle and speed: forward, sideways, spinning, field-relative, speed limiting, and the X-lock. Catches swapped modules and wrong directions. | `src/test/java/frc/robot/subsystems/DriveSubsystemTest.java` |
| **PathPlanner file checks** | Every path and auto in `src/main/deploy/pathplanner` loads, and every path an auto uses exists. | `src/test/java/frc/robot/PathPlannerFilesTest.java` |
| **Example unit test** | A simple example to copy when you write your own test. | `src/test/java/frc/robot/util/ConversionsTest.java` |

If a constants check fails after you changed a value **on purpose**, confirm the new value with a mentor,
then update the limit in the test in the same PR and explain why in the PR description.

**Run the tests on your laptop before opening a PR:**

```bash
./gradlew test
```

(or **WPILib menu → Test Robot Code**). `./gradlew build` also runs them.

**Writing your own unit test** — copy the example in
[`src/test/java/frc/robot/util/ConversionsTest.java`](src/test/java/frc/robot/util/ConversionsTest.java):

1. Put the test in `src/test/java`, in the **same package** as the code it tests, named `<ClassName>Test.java`.
2. Add a method with `@Test` whose name says what it checks, e.g. `armCannotGoPastMaxAngle()`.
3. Call your code with known inputs and check the answer with `assertEquals(expected, actual, 1e-9)`,
   `assertTrue(...)`, or `assertThrows(...)`.

**Rule of thumb:** if you add logic that does math or makes a decision, add a test for it.

**If the Build check fails on your PR:** click **Details** next to the ❌, scroll to the first red error, and
look for the line `frc.robot....` — that's where the problem is. For test failures, the **test-report**
download at the bottom of the run's *Summary* page shows exactly which test failed and why.

> Tests can't catch everything (wiring, motor direction, PID tuning). Always test on the real robot with
> a mentor before a competition.

---

## Building and deploying to the robot

1. Connect to the robot (USB, Ethernet, or robot Wi-Fi).
2. In WPILib VS Code: **WPILib menu (W icon) → Deploy Robot Code**, or run `./gradlew deploy`.
3. Open the **FRC Driver Station** and enable the robot **only when a safety mentor says it's OK**.

**Only deploy code from `main` (or a coach-approved branch) to the competition robot.**

---

## Version history and releases

This repository keeps its history automatically — you don't need to do anything special.

- **Every commit** is saved forever in Git. See it under the **Commits** link on the repo's main page,
  or run `git log --oneline`.
- **Every merged PR** is automatically added to a running **Release PR** (titled
  `chore(main): release x.y.z`) that collects changes and updates [`CHANGELOG.md`](CHANGELOG.md).
- **When a coach merges the Release PR**, GitHub automatically:
  - bumps the version number in `version.txt`,
  - creates a tag like `v1.3.0`,
  - publishes a **Release** with a list of every change.
- Coaches typically cut a release **before each competition** (and after major changes), so we always know
  exactly which code was on the robot at each event. To go back to an old version:
  ```bash
  git checkout v1.3.0
  ```

See all releases at https://github.com/FRCTeam11931/Season2027-RobotCode/releases

---

## Rules for students

1. **Never commit to `main`.** Always use a branch and a PR.
2. **Pull before you start** working, every time.
3. **One task per branch / PR.** Small PRs get reviewed and merged faster.
4. **Code must build** before you open a PR.
5. **Use a proper PR title** (`feat:`, `fix:`, `tune:` ...).
6. **Never commit passwords, API keys, or personal info.**
7. **Don't force-push** (`git push --force`) to shared branches.
8. **Ask for help early.** Being stuck for 20 minutes is a good reason to ask a mentor.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `git push` asks for a password | GitHub needs a token, not your password. Easiest fix: use GitHub Desktop or sign in through WPILib VS Code's *Accounts* menu. |
| "Your branch is behind" | `git pull upstream main` |
| Merge conflict | Open the conflicted file in VS Code, choose *Accept Current / Incoming / Both*, save, then `git add .` and `git commit`. Ask a mentor if unsure. |
| PR title check failed ❌ | Edit the PR title on GitHub to start with `feat:`, `fix:`, etc. |
| Build check failed ❌ | Click **Details** next to the check to see the error, fix it, commit, and push. See [Tests](#tests-how-we-keep-main-from-breaking). |
| "This branch is out-of-date with the base branch" | Someone else merged first. Click **Update branch** on the PR (or `git pull upstream main` then `git push`), and the checks re-run. |
| Tests fail with `HAL` / `UnsatisfiedLinkError` on your laptop | In `build.gradle`, set `def includeDesktopSupport = true`. |
| I committed to `main` on my fork by accident | `git branch my-new-branch` then `git reset --hard upstream/main` — ask a mentor first. |

Useful links: [WPILib Docs](https://docs.wpilib.org) · [Git basics](https://docs.github.com/en/get-started/using-git/about-git) · [Chief Delphi](https://www.chiefdelphi.com)

---

## For coaches and mentors

- **Organization owners** (full admin): manage at
  https://github.com/orgs/FRCTeam11931/people. Keep **at least two owners** at all times so the team never
  loses access if one coach leaves.
- **Adding students:** *Org → People → Invite member* with the role **Member**.
  Members get **Read** access by default (enough to fork and open PRs). To let a trusted student lead push
  branches directly to the team repo, give them **Write** under *Repo → Settings → Collaborators and teams*.
- **Branch protection on `main`:** requires a PR, 1 approving review, a passing `build` check (compile +
  all tests), branches **up to date with `main`** before merging, resolved conversations, and linear
  history. Edit under *Repo → Settings → Branches*.
- **At kickoff — adding the WPILib project:** in WPILib VS Code, *Create a new project* → Java →
  *Command Robot*, team 11931, into a temporary folder. Copy everything **except** `src/test` and
  `src/main/java/frc/robot/util` (already in this repo) into the repo root, keeping package `frc.robot`
  and class `Robot`. Then in `build.gradle` set `def includeDesktopSupport = true` (needed for the
  tests) and open it as the first PR. The Build check starts compiling and testing from then on.
- **Merging:** only **Squash and merge** is enabled, so the PR title becomes the commit message that the
  version history is built from. Fix a bad title before merging.
- **Releasing:** merge the open `chore(main): release x.y.z` PR. Do this before each event.
- **Next season:** create a new repo (e.g. `Season2028-RobotCode`) and copy the `.github/` folder,
  `release-please-config.json`, `.release-please-manifest.json` (reset to `0.0.0`), and this README.
