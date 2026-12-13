# CI on Gitea

GitHub's **CI** workflow requests one mirror sync and one dispatch.
A green `dispatch` confirms that Gitea accepted the request. Check these
six statuses on the GitHub commit to see the actual results.

| Status | Checks |
| --- | --- |
| `gitea-ci/quality` | ktlint and the convention plugin build |
| `gitea-ci/android` | Debug and release APKs and Android host tests |
| `gitea-ci/desktop` | Desktop distribution, app and database tests, SQLDelight migration verification and feature tests |
| `gitea-ci/apple` | Debug simulator framework, unsigned Xcode simulator app and feature tests. Full builds also link the device release framework. |
| `gitea-ci/server` | Server tests, coverage, timing budgets, installed distribution and Docker restart with SQLite |
| `gitea-ci/linux` | Linux DEB installer |

## Routing

Every branch push in this repository dispatches all six checks to Gitea.
Internal PRs use the statuses on the head SHA. Opening, reopening or
updating a PR does not trigger a second dispatch. To build a branch
without pushing, select it under **CI → Run workflow**. Only `main` links
the Apple device release framework. Tag pushes and branch deletions do
not dispatch CI.

**External PR checks** runs only for PRs from forks. It uses GitHub-hosted
Linux with read-only access for Android, desktop, quality, the Linux DEB
and server checks, including the Docker restart test. It skips Apple and
has no Gitea credentials.

The dispatcher waits for the exact commit to reach the pull mirror. Gitea
loads `.gitea/workflows/ci.yaml` from the mirrored branch. Each job
checks out and verifies the requested SHA. On PRs, this is the head commit,
which may differ from GitHub's test merge. Limit write and manual dispatch
permissions to trusted maintainers because the runners execute the branch's code.

GitHub builds the DMG and MSI installers on pushes and PRs to `main`
and publishes releases on version tags.
A failed dispatch does not rerun builds on GitHub.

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
- Use the GHN runner labeled `ubuntu-e2e` for the server and Linux jobs.
  It needs Git, Node, Python 3 with SQLite, flock, a working Docker CLI
  with a local daemon, and Debian packaging tools including fakeroot.
  The workflow sets up JDK 21 and serializes Gizmo builds on this host
  to avoid competing with the server timing tests. The Docker check
  uses an isolated build context and a temporary database, then removes
  its own image, containers and temporary files.

## Verification and retries

Each job posts pending when it starts, then posts its own result. Jobs
can queue on the shared runners. If a status is missing, check the queue and
the initial status step in Gitea. Android and desktop XML reports are
available in the run's artifacts, alongside `server-results` and
`desktop-Linux`. The server job requires at least 85 correctness tests
and five timing tests. Each platform must execute at least 75
feature tests without errors, failures or skips. Desktop also requires four
app tests and one database test.

If the runner disconnects or a callback fails, a status can stay pending.
Confirm the original run has stopped before retrying the GitHub dispatch
job for the same commit. Overlapping runs share status names.

Run the Mac checks from the repository root with these commands.

```bash
export JAVA_HOME=$(/usr/libexec/java_home -F -v 21)
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
bash .github/scripts/client-ci.sh quality
bash .github/scripts/client-ci.sh android
bash .github/scripts/client-ci.sh desktop
bash .github/scripts/client-ci.sh apple debug  # use full to include the device release link
```
