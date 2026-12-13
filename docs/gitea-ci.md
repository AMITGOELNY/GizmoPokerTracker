# Client CI on Gitea

GitHub's **Client CI** workflow requests one mirror sync and one dispatch.
A green `dispatch` confirms that Gitea accepted the request. Check these
four statuses on the GitHub commit to see the actual results.

| Status | What the Mac runs |
| --- | --- |
| `gitea-ci/quality` | ktlint and the convention plugin build |
| `gitea-ci/android` | Debug and release APKs and Android host tests |
| `gitea-ci/desktop` | Desktop distribution, app and database tests, SQLDelight migration verification and feature tests |
| `gitea-ci/apple` | Debug simulator framework, unsigned Xcode simulator app and feature tests. Full builds also link the device release framework. |

## Routing

Pushes to `main` and manual runs on `main` use the full build. For PRs into
`main`, the Mac only runs same-repository changes authored and triggered by
the repository owner. PRs skip the Apple release link. Other PRs, including
forks, run the Android, desktop and quality checks on GitHub-hosted Linux
without access to Gitea credentials or the Mac. They skip Apple checks.

The dispatcher waits for the exact commit to reach the pull mirror. Gitea
loads `.gitea/workflows/client-ci.yaml` from the mirrored branch. Each job
checks out and verifies the requested SHA. On PRs, this is the head commit,
which may differ from GitHub's test merge. Limit write and manual dispatch
permissions to trusted maintainers because the Mac executes the branch's code.

GitHub still runs server checks, builds the DMG, MSI and DEB installers,
and publishes releases. A failed dispatch does not rerun builds on GitHub.

## Runner and credentials

- Set GitHub Actions variables `GITEA_URL` (HTTPS base URL) and `GITEA_REPO`
  (owner/repository). The GitHub secret `GITEA_TOKEN` needs permission to
  sync the mirror, read commits and dispatch workflows.
- Enable Actions on the Gitea pull mirror. Set the Gitea repository secret
  `GH_PAT` to a GitHub token with commit status write access for Gizmo.
  Status links expose the Gitea run URL on public commits.
- Use an Apple Silicon runner labeled `macos-latest` with Xcode, an iOS
  simulator runtime, JDK 21, Python 3, Git and Node for checkout. Install
  Android platform 37.2 and build tools 36.0.0 in `ANDROID_HOME` or
  `~/Library/Android/sdk` before starting the runner.

## Verification and retries

Each job posts pending when it starts, then posts its own result. Jobs
can queue on the shared Mac. If a status is missing, check the queue and
the initial status step in Gitea. Android and desktop XML reports are
available in the run's artifacts. Each platform must execute at least 75
feature tests without errors, failures or skips. Desktop also requires four
app tests and one database test.

If the runner disconnects or a callback fails, a status can stay pending.
Confirm the original run has stopped before retrying the GitHub dispatch
job for the same commit. Overlapping runs share status names.

To reproduce individual checks from the repository root on the Mac

```bash
export JAVA_HOME=$(/usr/libexec/java_home -F -v 21)
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
bash .github/scripts/client-ci.sh quality
bash .github/scripts/client-ci.sh android
bash .github/scripts/client-ci.sh desktop
bash .github/scripts/client-ci.sh apple debug  # use full to include the device release link
```
