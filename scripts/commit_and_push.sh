#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(git rev-parse --show-toplevel 2>/dev/null || echo $(pwd))"
cd "$REPO_ROOT"

BRANCH="2023903693"
COMMIT_MSG="CI: make workflow self-hosted friendly; Fix Movie entity column name"

echo "Repository root: $REPO_ROOT"
echo "Current branch: $(git rev-parse --abbrev-ref HEAD)"

echo "\n== Git status (short) =="
git status --porcelain -b || true

# Stage the expected files
echo "\nStaging workflow and Movie entity changes..."
git add .gitea/workflows/2023903693.yaml movie-api/src/main/java/com/movies/model/Movie.java || true

# Commit if there are staged changes
if git diff --cached --quiet; then
  echo "No staged changes to commit."
else
  git commit -m "$COMMIT_MSG"
fi

# Show untracked files
echo "\nUntracked files:" 
UNTRACKED=$(git ls-files --others --exclude-standard)
if [ -z "$UNTRACKED" ]; then
  echo "  (none)"
else
  echo "$UNTRACKED"
fi

# Detect accidental file name (the one we saw earlier may contain spaces)
ACCIDENTAL_PATTERN='-u origin'
ACCIDENTAL_FOUND=""
while IFS= read -r f; do
  if [[ "$f" == *"$ACCIDENTAL_PATTERN"* ]]; then
    ACCIDENTAL_FOUND="$f"
    break
  fi
done <<< "$UNTRACKED"

if [ -n "$ACCIDENTAL_FOUND" ]; then
  echo "\nFound suspicious untracked file: '$ACCIDENTAL_FOUND'"
  read -p "Remove this file? [y/N] " yn
  case "$yn" in
    [Yy]* ) echo "Removing $ACCIDENTAL_FOUND"; rm -v -- "$ACCIDENTAL_FOUND";;
    * ) echo "Skipping removal.";;
  esac
fi

# Push branch
echo "\nPushing branch $BRANCH to origin..."
git push origin "$BRANCH"

echo "\nDone."
