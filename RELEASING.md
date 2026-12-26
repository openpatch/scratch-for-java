# Releasing

The documentation's interactive examples run in [Codebude](https://github.com/openpatch/codebude),
which is built from this repository's sources and comes to the documentation with
[Hyperbook](https://github.com/openpatch/hyperbook). So the order is: Codebude, Hyperbook, then the
library. The documentation then deploys with an IDE that knows the new version.

A release that changes no public API can skip steps 3 to 5: the documentation then keeps running with
the library version of the last Codebude.

## 1. Prepare the changeset

- Add `.changeset/<name>.md` with frontmatter `type: patch|minor|major`. Only
  changes that reach the user get a changeset; documentation, tests, examples,
  tooling and CI changes get none.
- The version in the poms is owned by the Version Bump workflow — never edit it
  by hand. The Check Version workflow fails on a pom/changelog mismatch.
- Never `mvn install` on a release branch: the poms still carry the released
  version, and an install would overwrite it in `~/.m2` for every other project
  on the machine (Studio). Build inside the reactor (`mvn package -pl <module> -am`).
- Try new API in Codebude: it builds from the checkout next to it (see [Test locally](#test-locally)).
  What needs the page's help (files, input, windows) is in Codebude's `packages/scratch`. Tag what
  cannot work in a browser with `@desktop-only`.

## 2. Merge to main

Push or merge to `main` with the changeset. The Version Bump workflow bumps every
module in lockstep, regenerates the catalogs, and opens the "Release vX.Y.Z" PR.

GitHub starts no workflows for a PR that a workflow opened, so the release PR
shows no checks. Close and reopen it to run them. The Release workflow validates
again before it deploys either way.

## 3. Release Codebude

In the Codebude repository:

1. Set `ref` of `openpatch/scratch-for-java` in `.github/workflows/pages.yml` to the last commit of
   the release PR, and push.
2. When its workflow is green, push a tag `v…`. The workflow attaches `dist-embedded.zip` to the
   release.

## 4. Upload it to the CDN

With `scripts/publish-cdn.mjs`, to `https://cdn.openpatch.org/codebude/<tag>/`; see
`platforms/cloud/docs/cdn-releases.md` in the Hyperbook repository.

## 5. Point Hyperbook at it

In the Hyperbook repository:

1. `packages/markdown/ide-releases.json`: set `"codebude"` to the new tag. The
   tests read the pin from this file, so there is no second place to update.
2. Add a changeset for `@hyperbook/markdown` and `hyperbook` (patch): "Update Codebude to <tag>: <what changed>."
3. Push to `main`; the changesets workflow opens the Version Packages PR. Merge it to publish to npm.

## 6. Merge the release PR

Merge "Release vX.Y.Z" on this repo. The Release workflow deploys to Maven
Central, builds the fat jar, the NRW jar and the catalogs zip, and creates the
GitHub release. The same push runs the Documentation workflow, which builds the
docs with the newest Hyperbook and deploys them to GitHub Pages. If Hyperbook was not on npm
yet, re-run that workflow from the Actions tab afterwards. `build.sh` refuses a Hyperbook that
does not know the `:::codebude` element; the published site then stays as it was.

## Afterwards

- Verify scratch4j.openpatch.org: an interactive example compiles and runs, also one with new API.
- Update Studio's templates (`catalogs/README.md`).

## Test locally

Everything can be tried before any release, with `codebude` and `hyperbook` checked out next to this
repository. JDK 25, Node and pnpm are needed.

```bash
# 1. Codebude with this checkout's library
cd ../codebude
npm run build

# 2. Hyperbook with this Codebude
cd ../hyperbook/packages/markdown
pnpm run build:pkg
npx tsc --project tsconfig.build.json --declaration --emitDeclarationOnly
mkdir -p dist/assets/directive-codebude/include
rsync -a --delete ../../../codebude/packages/ide/dist/standalone/ dist/assets/directive-codebude/include/
cd ../hyperbook
pnpm run build

# 3. the documentation with this Hyperbook; the path starts at docs/
cd ../../../scratch-for-java
HYPERBOOK="node ../../hyperbook/packages/hyperbook/dist/index.js" ./build.sh
npx serve docs/.hyperbook/out
```

`npm start` in the Codebude repository serves its own app at http://127.0.0.1:4180/app/, with this
library's demos and reference.
