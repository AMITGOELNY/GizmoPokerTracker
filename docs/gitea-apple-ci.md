# Apple CI pilot on Gitea

GitHub keeps running the full Apple job and all other checks. The pilot adds a
separate `gitea-ci/apple` commit status. A green **Dispatch Gitea Apple pilot**
job only confirms that Gitea accepted a request. Leave both pilot checks
optional while comparing results.

## First run

1. Wait until the Gitea pull mirror has the merged `main` commit and
   `.gitea/workflows/apple.yaml`. Confirm the Actions tab lists **Apple pilot**.
2. Check the GitHub Actions variables `GITEA_URL` (HTTPS base URL) and
   `GITEA_REPO` (owner/repository). The GitHub secret `GITEA_TOKEN` needs
   permission to sync the mirror, read commits and dispatch workflows. On
   Gitea, set the repository secret `GH_PAT` to a GitHub token with commit
   status write access for this repository only. The status links to the
   Gitea run, so the host and run URL will be visible on public commits.
3. Have an Apple Silicon runner with the `macos-latest` label online. It needs
   Xcode with an iOS simulator runtime, JDK 21, Python 3, Git, Node for
   checkout, and the Android SDK at `ANDROID_HOME` or `~/Library/Android/sdk`.
4. In GitHub Actions, select **Dispatch Gitea Apple pilot**, then **Run workflow**
   on `main`. This manual run works with automatic dispatch disabled.
5. Check the GitHub commit for `gitea-ci/apple`. It should go pending when
   the runner starts, link to the Gitea job, then report its result. Verify
   the checked-out SHA, both frameworks, the unsigned simulator app, and
   the four feature suites (at least 75 tests total, no skips).

## Automatic dispatch and rollback

Set the GitHub repository variable `GITEA_APPLE_PILOT` to `true` only after
the manual run passes. Pushes to `main` run the full build. Owner-authored
same-repository PRs targeting `main` and triggered by the owner run the debug
build and simulator tests. Other PRs, including forks, use GitHub alone.

The dispatcher loads the Gitea workflow from `main`. The Mac checks out the
exact PR head or push SHA and runs that commit's build scripts. Keep access
to the shared runner and manual dispatch limited to trusted maintainers.
A PR head can differ from the merge commit that GitHub tests.

Delete the variable or set it to `false` to stop new automatic dispatches.
Cancel already queued builds in Gitea. A lost runner or interrupted callback
can leave a pending status. Inspect the Gitea run before retrying the same
commit. Avoid overlapping retries on one SHA because they share a status.

## Local checks

On the Mac, run `bash .github/scripts/apple.sh debug` and then
`bash .github/scripts/apple.sh tests`. Use `full` instead of `debug` to
also link the device release framework. Lint both workflow directories with
`actionlint .github/workflows/*.yml .gitea/workflows/apple.yaml`.
