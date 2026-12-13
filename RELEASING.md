# Releasing

Prepare both PRs in **scratch-for-java**. Merge and release **online-ide**
first, update **hyperbook** and wait for npm, then merge the library release.
The browser runtime can be built from the generated files before Maven Central
publishes the library. This order lets the docs deploy with the new IDE.

## One-time setup for automatic sync PRs

In scratch-for-java, add the Actions secret `ONLINE_IDE_TOKEN`. Use a fine-grained
GitHub token restricted to `openpatch/online-ide` with **Contents** and **Pull
requests** set to **Read and write**. The workflow uses it only to update the
`scratch-for-java-sync` branch and PR. Keep hand-written runtime changes on
a separate branch because the next bump can replace the generated branch.
Without the secret, Version Bump provides a patch instead.

## Before the release: browser support in online-ide main

Version Bump generates the sync from online-ide **main**. Land hand-written
browser runtime for new API (a separate online-ide PR, with its probes) before
the changeset reaches scratch-for-java main, or run Version Bump again once it
has. The run summary and the release PR list every API group still awaiting
browser support.

## 1. Prepare the changeset

- Add `.changeset/<name>.md` with frontmatter `type: patch|minor|major`. Only
  changes that reach the user get a changeset; documentation, tests, examples,
  tooling and CI changes get none.
- The version in the poms is owned by the Version Bump workflow — never edit it
  by hand. The Check Version workflow fails on a pom/changelog mismatch.
- Never `mvn install` on a release branch: the poms still carry the released
  version, and an install would overwrite it in `~/.m2` for every other project
  on the machine (Studio). Build inside the reactor (`mvn package -pl <module> -am`).

## 2. Merge to main

Push or merge to `main` with the changeset. The Version Bump workflow bumps every
module in lockstep, regenerates the compatibility artifacts and catalogs
(`compatibility/browser-policy.json` included), and opens the "Release vX.Y.Z" PR.

GitHub starts no workflows for a PR that a workflow opened, so the release PR
shows no checks. Close and reopen it to run them. The Release workflow validates
again before it deploys either way.

## 3. Synchronize online-ide

Follow the link in the release PR or Version Bump run summary. Review the
library's browser policy and API inventory alongside the generated IDE changes.

- **PR link** — wait for online-ide CI and merge the companion PR.
- **Patch link** — download and unzip the artifact. On a fresh branch from
  online-ide main, run `git apply /path/to/online-ide.patch`, commit the changes
  and open a PR. Wait for CI and merge it. Check the workflow log if you
  expected an automatic PR.
- **Already current** — no sync commit is needed.

If main has moved or the patch has expired, run Version Bump again on
scratch-for-java main with the changeset still present. To sync locally instead,
run the following from the library release branch and review both checkouts:

```bash
scripts/sync-online-ide.sh /path/to/online-ide
```

This regenerates and checks the contract, catalogs, probes, parity fixture and
assets. It also refreshes the library's API inventory from the IDE. To run the
IDE checks locally:

```bash
cd /path/to/online-ide
npm ci
npm run test:ci
npm run browser:install -- --with-deps
npm run test:browser
```

The Release workflow checks online-ide main again before deploying to Maven
Central. If that check fails, finish the sync and rerun validation.

From the moment the sync PR is merged until the release PR is, online-ide main
is ahead of scratch-for-java main, so the browser check of every other
scratch-for-java PR and push fails. Merge nothing else to scratch-for-java main
in between; the checks pass again once the release is merged (re-run them).

## 4. Release online-ide

The embedded build publishes itself when a GitHub release is created. Tag the updated `main`
with the package version and the next `-hyperbook.<build>` number, then create
the release:

```bash
cd /path/to/online-ide
git switch main
git pull --ff-only origin main
version=$(node -p "require('./package.json').version")
build=$(( $(git ls-remote --tags origin 'v*-hyperbook.*' | grep -o 'hyperbook\.[0-9]*' | sort -t. -k2 -n | tail -1 | cut -d. -f2) + 1 ))
tag="v$version-hyperbook.$build"
git tag "$tag" && git push origin "$tag"
gh release create "$tag" --notes "Embedded build for Hyperbook: <what changed>"
```

The Release Embedded Build workflow builds `dist-embedded.zip`, attaches it to
the release, and publishes it to `https://cdn.openpatch.org/onlineide/$tag/`
(see online-ide's `docs/cdn-releases.md`). The playground deploys itself on push
to `main`.

## 5. Point hyperbook at the new build

In the hyperbook repo:

1. `packages/markdown/ide-releases.json`: set `"onlineide"` to the new tag. The
   tests read the pin from this file, so there is no second place to update.
2. Add `.changeset/online-ide-build-<n>.md`:

   ```md
   ---
   "@hyperbook/markdown": patch
   "hyperbook": patch
   ---

   Update the Online IDE runtime to build <n>: <what changed>.
   ```

3. Push to `main`; the changesets workflow opens the Version Packages PR. Merge
   it to publish to npm.

## 6. Merge the release PR

Merge "Release vX.Y.Z" on this repo. The Release workflow deploys to Maven
Central, builds the fat jar, the NRW jar and the catalogs zip, and creates the
GitHub release. The same push runs the Documentation workflow, which builds the
docs with the newest Hyperbook and deploys them to GitHub Pages — consistent
with the new IDE if steps 4–5 are done. Otherwise re-run it from the Actions tab.

## Afterwards

- Verify scratch4j.openpatch.org: an interactive example compiles and runs
  against the new runtime.
- The browser policy (`compatibility/browser-policy.json`) was regenerated by
  the Version Bump workflow; review it in the release PR.
- `online-ide-nrw` is a separate fork. If the NRW IDE should follow a release,
  sync it the same way (step 3) and release it separately.
