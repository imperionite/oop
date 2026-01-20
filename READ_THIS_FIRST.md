# READ THIS FIRST

**Employee & Payroll System – Developer Onboarding Guide**

> ⚠️ **Read this document completely before editing any code.**
> This project is intentionally structured to allow parallel development.
> Ignoring these rules may break the system for everyone.

---

## What Kind of Project Is This?

This is an **Object-Oriented Programming (OOP) academic project** designed with:

- Interfaces (contracts)
- Clear separation of responsibilities
- Minimal coupling between components

You are **not expected to understand everything at once**.
You are expected to **be mindful about the boundaries**.

---

## How This Project Is Designed to Work

### High-Level Rule

> **Each layer talks only to the layer directly below it, and only through interfaces.**

```
UI (view)
 ↓
Services (service)
 ↓
Data Access (dao)
 ↓
CSV Files (resources)
```

If you break this rule, the architecture breaks.

---

## Your First Step (DO THIS FIRST)

Before writing any code:

1. **Find your assigned class**
2. **Read the interface it implements**
3. **Read the JavaDoc comments**
4. **Read the skeleton TODOs**

- 📌 The interface is the **law**.
- 📌 The implementation is **our responsibility**.

---

## Files You Are ALLOWED to Edit

You should **ONLY** edit the file assigned to you:

| Layer          | File                                      |
| -------------- | ----------------------------------------- |
| Payroll        | `PayrollServiceImpl.java`                 |
| DAO            | `EmployeeDaoImpl.java`                    |
| Authentication | `AuthServiceImpl.java` _(Lead-owned)_     |
| UI             | `LoginFrame`, `MainFrame` _(if assigned)_ |

If you are unsure → **ask the lead before editing**.

---

## Files You Must NOT Edit (Locked)

❌ **DO NOT EDIT THESE FILES WITHOUT PERMISSION**

### Interfaces (Contracts)

- `IEmployeeDao`
- `IPayrollService`
- `IAuthService`

### Domain Models

- `Employee`
- `Payslip`
- `User`

### Entry Point

- `Main.java`

📌 These files define how the system fits together.
📌 Changing them affects everyone.

---

## Why Interfaces Are Important

Interfaces allow us to:

- Work independently
- Test our code without waiting for others
- Replace implementations later (CSV → Database)

If you **change an interface**, all other layers may break.

---

## What NOT to Do

- Do NOT put logic in the UI
- Do NOT read CSV files from services
- Do NOT calculate payroll inside models
- Do NOT calculate payroll inside models
- Do NOT hardcode tax values
- Do NOT “just try something” in locked files

If something feels unclear — **ask first**.

---

## How to Know If You’re Doing It Right

You are doing it correctly if:

- Your class compiles by itself
- You only touched your assigned file
- You followed the interface exactly
- You did not copy logic from the UI
- You comment your work clearly

---

## If You Are Stuck

Do this in order:

1. Re-read the interface
2. Re-read the JavaDoc
3. Check similar methods in the skeleton
4. Ask the lead with a \*_specific question_

## Technical Collaboration Guide

### Required Software (All Team Members)

#### Java Development Kit

- **Java 17 (required)**
- Verify installation:

```bash
java -version
```

Expected output:

```
java 17.x.x
```

---

#### Visual Studio Code

Install:

- Visual Studio Code
- **Extension Pack for Java**

No separate Maven extension is needed.

---

#### Git

Verify:

```bash
git --version
```

---

### Cloning the Repository

```bash
git clone git@github.com:imperionite/oop.git
cd oop
```

---

### Maven Wrapper (Important)

#### Purpose

The Maven Wrapper ensures:

- Consistent Maven version across all machines
- No dependency on system-installed Maven
- Reproducible builds on any OS

#### Required Files

The following must exist in the project root:

```
mvnw
mvnw.cmd
.mvn/wrapper/
```

Always use the Maven Wrapper (`mvnw`) for builds and execution.

---

#### First-Time Setup (Mandatory)

After cloning the project:

#### macOS / Linux

```bash
./mvnw clean install
```

#### Windows

```bash
# Powershell and Command Prompt
.\mvnw.cmd clean install

# Alternative (PowerShell shorthand)
.\mvnw clean install

```

This step downloads Maven, resolves dependencies, and builds the project.

---

### Running the Application

### Option A: NetBeans/Using VS Code (Recommended for daily work)

- Open the project root folder
- Use the **Maven** panel → `exec` → `exec:java`
- Or use the Run/Debug buttons after a successful build

### Option B: Using CLI

```bash
# Powershell shorthand
.\mvnw exec:java

# Powershell & Command Prompt
.\mvnw.cmd exec:java

```

---

### Daily Development Workflow

#### Start of work session

```bash
git pull origin main
./mvnw clean install
```

#### During development

- Use VS Code Run/Debug features
- Ensure the project was built successfully first

---

### After Pulling Teammate Changes

After pulling changes that include:

- Java source files
- `pom.xml`
- Resources or configuration files

Run:

```bash
./mvnw clean install
```

This ensures all compiled artifacts and dependencies are up to date.

---

### Troubleshooting Build or Runtime Issues

#### Step 1: Clean rebuild

```bash
./mvnw clean install
```

#### Step 2: Clear local Maven cache (if needed)

macOS / Linux:

```bash
rm -rf ~/.m2/repository
```

Windows (PowerShell):

```powershell
Remove-Item -Recurse -Force ~/.m2/repository
```

Then rebuild:

```bash
./mvnw clean install
```

---

#### Project Rules (Important)

- Do not run Java files directly
- Do not use system Maven instead of the wrapper
- Do not commit the `target/` directory
- Do not use Java versions other than 17

---

#### VS Code Notes

- Maven support is included in the Java Extension Pack
- Maven Wrapper is automatically detected
- Use the Maven panel or Run button only after a successful build

---

### Common Commands Reference

| Task                 | Command                     |
| -------------------- | --------------------------- |
| Clean build          | `./mvnw clean install`      |
| Run application      | `./mvnw exec:java`          |
| Compile only         | `./mvnw compile`            |
| Resolve dependencies | `./mvnw dependency:resolve` |
| Pull updates         | `git pull`                  |

---

### Java Version Requirement

The project enforces Java 17:

```xml
<maven.compiler.release>17</maven.compiler.release>
```

Builds will fail if another Java version is used.

---

## Git Collaboration & Coding Workflow

This guide explains **how to work on code locally**, follow the **branching rules**, create a **Pull Request (PR)**, and **sync your local `main` branch** after changes are merged.

> The repository **does not allow direct merges to `main`** without peer review.

---

### 🪬 Core Collaboration Rules

1. Never commit directly to `main`.
2. Always create a feature branch.
3. Branch name must follow the required format.
4. All changes must go through a Pull Request.
5. At least one peer review is required.
6. Only the checker merges to `main`.
7. Announce your PR in the group chat.
8. `target/` folder is ignored automatically by `.gitignore`. Do not commit it.

---

### Branch Naming Convention

**Format:**

```
scope/first-name-branch-name
```

**Examples:**

```
feature/john-login-ui
fix/maria-csv-parser
refactor/anna-payroll-service
```

**Rules:**

- Lowercase only
- Use hyphens (`-`), not spaces
- `scope` examples: `feature`, `fix`, `refactor`, `docs`, `test`

---

### Starting New Work (Local Setup)

#### Step 1: Make sure local `main` is up to date

```bash
git checkout main
git pull origin main
```

#### Step 2: Create a new branch

```bash
git checkout -b feature/your-name-branch-name
```

Example:

```bash
git checkout -b feature/john-login-ui
```

---

### Coding Locally

1. Write or update code.
2. Run and test the application locally:

```bash
./mvnw clean install
```

Do **not** proceed if the build fails.

---

### Committing Your Changes

#### Step 1: Check changed files

```bash
git status
```

#### Step 2: Stage files

```bash
git add .
```

#### Step 3: Commit with a clear message

```bash
git commit -m "Add login validation logic and update UI fields for user feedback"
```

**Guidelines for commit messages:**

- Use **present tense**
- Be **descriptive**, explaining what was changed and why
- Short messages are okay sometimes, but **longer, clear messages are recommended**
- Example of a longer descriptive message:

```
Implement CSV export for employee payroll.
- Added PayrollExporter class
- Updated EmployeeDaoImpl to support export
- Added unit tests for export functionality
```

---

### Pushing Your Branch to Remote

```bash
git push origin feature/your-name-branch-name
```

Example:

```bash
git push origin feature/john-login-ui
```

This creates the remote branch and allows you to create a Pull Request.

---

### Creating a Pull Request (PR)

1. Go to the repository on GitHub.
2. You will see a prompt to **Create Pull Request**.
3. Base branch: `main`
4. Compare branch: your feature branch
5. Fill in the PR description:
   - What was changed
   - Why the change was made
   - Any notes for the reviewer

---

### Announcing the Pull Request

After creating the PR, **send a message to the group chat**:

Example:

> PR created: `feature/john-login-ui`
> Please review when available.

This ensures reviewers (usually the checker) are notified.

---

### During Code Review

- Be ready to:
  - Answer questions
  - Make requested changes

If changes are requested:

1. Update code locally
2. Commit changes (prefer descriptive messages)
3. Push to the same branch:

```bash
git add .
git commit -m "Fix review comments: update login validation messages"
git push origin feature/john-login-ui
```

The PR updates automatically.

---

### After PR Approval and Merge

Once the checker merges your PR into `main`:

#### Step 1: Switch to local `main`

```bash
git checkout main
```

#### Step 2: Pull the latest changes

```bash
git pull origin main
```

Your local `main` is now up to date.

#### Step 3: (Optional) Delete local feature branch

```bash
git branch -d feature/your-name-branch-name
```

Example:

```bash
git branch -d feature/john-login-ui
```

---

### Keeping Feature Branch Updated

If `main` changes while your PR is still open:

```bash
git checkout feature/your-name-branch-name
git pull origin main
```

Resolve conflicts if needed, then:

```bash
git push origin feature/your-name-branch-name
```

---

### Important Rules to Avoid Problems

- Do not force-push unless instructed.
- Do not merge `main` into your branch unnecessarily.
- Always pull `main` before starting new work.
- Ensure builds pass before pushing.

---

### Recommended Daily Workflow

1. Pull latest `main`
2. Create a new branch
3. Code and test locally
4. Commit and push to remote branch
5. Create PR
6. Notify group chat
7. Address review feedback
8. After merge, update local `main`
