# Personal Expense Tracker

A JavaFX-based desktop application for tracking personal expenses with features like expense categorization, history view, and basic reporting.

---

## Features

- Add, edit, and delete expenses
- Categorize expenses
- View expense history with date range filtering
- Category-wise expense breakdown with percentages
- Local data storage using H2 database

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

## Run locally (build & run)

Open a PowerShell or terminal in the project root (where `pom.xml` lives) and run:

```powershell
mvn clean install
mvn javafx:run
```

These two commands will build the project and start the JavaFX desktop app.

---

## Prepare and push this project to GitHub

This repository now includes a recommended `.gitignore` to exclude build output, IDE metadata and local H2 files. Before pushing, make sure you don't include any local DB files or credentials.

Suggested steps (PowerShell):

```powershell
# go to project folder
cd e:\projects\seedha\expense-tracker

# initialize git if needed
git init

# add remote (replace with your fork or the target repo URL)
# HTTPS example (you'll be prompted for credentials or use PAT):
git remote add origin https://github.com/zSat2/Expense-Tracker.git

# or SSH example (requires SSH key configured in GitHub):
# git remote add origin git@github.com:zSat2/Expense-Tracker.git

# add files, commit and push
git add .
git commit -m "Initial commit: Expense Tracker project"
git branch -M main
git push -u origin main
```

If you don't have push access to `zSat2/Expense-Tracker`, fork the repo in GitHub, set your fork as the `origin` remote URL, push to your fork, then open a Pull Request.

---

## Continuous Integration (GitHub Actions)

A simple CI workflow (`.github/workflows/maven.yml`) is included. It runs `mvn -B clean verify` on push and pull requests to `main`.

When you push, GitHub Actions will run the build. If you want, you can add the workflow status badge here after the first successful run.

---

## Using the Application

### Main Dashboard
- Add new expenses using the form at the top
- View all expenses in the table below
- Select an expense to edit or delete it
- Categories are automatically loaded on startup

### History & Reports View
- Filter expenses by date range
- View total expenses for the selected period
- See category-wise breakdown with percentages

### Data Storage
- All data is stored locally in an H2 database (file-based by default)
- The H2 DB file is ignored by `.gitignore` so it won't be pushed

If you need to reset local data, stop the app and delete any `*.mv.db` files in the project folder (or the location configured in `application.properties`).

---

## Technical Details

Built with:
- Spring Boot 2.7.x
- JavaFX 17.x
- H2 Database
- Project Lombok (optional helper)

Architecture:
- Spring Boot for dependency injection and data access
- JavaFX for the user interface
- H2 for local data storage
- Repository pattern for data access
- Service layer for business logic

---

## Security & cleanup notes before pushing

- Remove or externalize any sensitive credentials in `src/main/resources/application.properties` before pushing.
- Ensure `.gitignore` contains `*.mv.db` so local H2 DB files are not committed.
- If a local DB was accidentally committed, remove it from the repo history using `git rm --cached <file>` and commit the change.

---

If you want, I can produce the exact PowerShell commands to (a) init git, (b) commit, and (c) push to either your fork or `zSat2/Expense-Tracker`, and walk you through any errors you encounter.
