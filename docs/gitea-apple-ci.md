# Apple CI on Gitea

GitHub dispatches the iOS build to the Gitea Mac. Check **gitea-ci/apple**
on the GitHub commit for the actual build result. **Dispatch Apple CI to Gitea**
only confirms Gitea accepted the request. GitHub still builds all desktop
installers, including the macOS DMG.

| GitHub event | Apple checks on Gitea |
| --- | --- |
| Push to `main` or manual run on `main` | Debug simulator framework, release device framework, unsigned simulator app and feature tests |
| Owner-authored PR from this repository into `main`, triggered by the owner | Debug simulator framework, unsigned simulator app and feature tests |
| Fork or other PR | No Apple job. The other GitHub checks still run. |

The dispatcher requests a pull mirror sync and waits for the exact GitHub
commit. Gitea loads `.gitea/workflows/apple.yaml` from the mirrored branch
and checks out the requested SHA. For PRs this is the head commit, which
can differ from GitHub's test merge. Keep manual dispatch and write access
limited to trusted maintainers. The shared Mac executes the branch's code.

## Configuration

- GitHub Actions variables `GITEA_URL` (HTTPS base URL) and `GITEA_REPO`
  (owner/repository). The GitHub secret `GITEA_TOKEN` needs permission to
  sync the mirror, read commits and dispatch workflows.
- Enable Actions on the Gitea pull mirror. Set the repository secret `GH_PAT`
  to a GitHub token with commit status write access for this repository only.
  Status links expose the Gitea run URL on public commits.
- Use an Apple Silicon runner with the `macos-latest` label, Xcode with an
  iOS simulator runtime, JDK 21, Python 3, Git, Node for checkout and the
  Android SDK at `ANDROID_HOME` or `~/Library/Android/sdk`.

## Verification and retries

Look for a pending status when the Mac starts, followed by a final result.
Check the linked run for the expected SHA and four simulator suites (at
least 75 tests total, no skips). If dispatch succeeded but the status is
absent, check the Gitea queue and the initial status step. A disconnected
runner or failed callback can leave a stale pending status.

Before retrying, check that the original job has stopped. Re-run the GitHub
dispatch job for that commit, or use **Run workflow** on `main` to build the
current default branch. Disable the dispatch workflow to pause new requests.
There is no automatic fallback to a GitHub-hosted Apple job.

For local checks on the Mac run `bash .github/scripts/apple.sh debug`, then
`bash .github/scripts/apple.sh tests`. Use `full` instead of `debug` to
include the device release framework.
