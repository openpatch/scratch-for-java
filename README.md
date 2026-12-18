# Scratch for Java

![](./docs/public/assets/logo.png)

To ease the transition from the block-based programming environment
[Scratch](https://scratch.mit.edu) to text-based programming in Java this
library was created. Therefore, the core elements of Scratch are remodeled.

- **Documentation**: https://scratch4j.openpatch.org
- **Repository:** https://github.com/openpatch/scratch-for-java
- **Community**: https://matrix.to/#/#openpatch:matrix.org

## Documentation

If you want to work on the documentation, run the
development server and edit the pages in `docs/book`.

```
cd docs
npx hyperbook@latest dev
```

The Tutorials, Guides and Live Examples sections each have one sidebar link.
Add new pages to both `index.md` and `index.de.md` in the corresponding folder.

Run `./scripts/reference-docs.sh` to rebuild the reference from Javadoc.
Use `@level beginner`, `@level advanced` or `@level expert` on a class or method.
An optional topic groups related methods, for example `@level beginner Motion`.
One tag covers all overloads on a method page. Untagged classes appear under
Expert. Untagged methods appear under Advanced for Beginner and Advanced
classes, and under Expert for Expert classes. All methods remain searchable.

## Library

Browser versions, API availability and synchronization commands are documented in
[compatibility/README.md](compatibility/README.md). The generated contract is
[compatibility/contract.json](compatibility/contract.json).

Game progress can be stored with
[`SaveData<T>`](extensions/save/src/main/java/org/openpatch/scratch/save/SaveData.java).
It saves public data fields as JSON in a stable user-data folder; the online IDE
uses IndexedDB through the same Java API. Storage and decoding failures raise
`IOException`, and missing slots use caller-supplied defaults without writing.
The [Coin Quest demo](examples/src/main/java/demos/saveSlots/README.md) uses built-in
assets and three save slots. Run `demos.saveSlots.SaveSlotGame`, or use its
[interactive documentation example](docs/book/examples/save-slots.md).

If you want to work on the library, you need Java 25 and Maven. The library
itself is built for Java 17; the tests compile the documentation's examples,
which need 25. Build and test every module with:

```
mvn test
```

`mvn verify` also builds the fat jar `all/target/scratch-<version>-all.jar`.
Do not run `mvn install` on a branch: the version in the poms is still the
released one, so an install would overwrite it in your local repository.

You can release the library with the following command:

```
mvn deploy -Pcentral
```

## Running anything, quickly

```
./scripts/run.sh
```

Pick a demo, a finished tutorial project or a reference example from a list and
it runs. Needs [fzf](https://github.com/junegunn/fzf).

```
./scripts/run.sh cat          # start with the list already filtered
./scripts/run.sh --demos      # only the demos
./scripts/run.sh --archives   # only the finished tutorial projects
./scripts/run.sh --reference  # only the reference examples
```

A query matching exactly one thing runs it without asking. The library and
examples are compiled if they have not been already, and the tutorial projects,
which are not part of the build, are compiled on the fly.

## Running the tutorial projects

`docs/archives` holds a finished project for every tutorial. They are handy for
checking that a change to the library has not broken what the documentation
teaches.

### With `run.sh`

```
./scripts/run.sh --archives
```

`run.sh` compiles the chosen project into `examples/target/archive-run` and runs
it against the library as it stands in your working copy.

### With Studio or VS Code

Those need a real jar in each project's `+libs` folder:

```
mvn package -pl all -am -DskipTests
./scripts/link-jar.sh
```

The script links the fat jar from `all/target/` into every project under
`docs/archives`, so any of them can be opened directly with Studio or VS Code.
It symlinks where it can and copies where it cannot, so it works on Windows too.

**Those jars are for local testing only.** They are git-ignored, and `build.sh`
removes them before the archives are zipped — a jar left in place would put 19 MB
inside every project download.

## Automatic Release Flow

For the automatic release flow you have to commit a changeset. This is a `.md`-file in the `.changeset` directory.

The file needs to have the following structure:

```md
---
type: patch | minor | major
---

A description of the changes made in this release.
```

When a pull request is merged, the changeset will trigger a GitHub action that will create a new pull request with the new version. After this pull request is merged, the new version will be released to Maven Central and Github releases.

## Maintainer

Mike Barkmin • [Mastodon](https://bildung.social/@mikebarkmin) • [GitHub](https://github.com/mikebarkmin/)

## Support

We are [happy to hear from you](mailto:contact@openpatch.org), if you need custom support or features for your application.

---

Scratch for Java is maintained by [OpenPatch](https://openpatch.org), an organization for educational assessments and training. If you need help [get in touch](mailto:contact@openpatch.org).

Scratch for Java is an independent project and is not affiliated with or endorsed by the Scratch Foundation or the Scratch Team.

## Special Thanks

The Scratch for Java library is profiled using [Java Profiler](https://www.ej-technologies.com/products/jprofiler/overview.html)

[![Java Profiler](https://www.ej-technologies.com/images/product_banners/jprofiler_large.png)](https://www.ej-technologies.com/products/jprofiler/overview.html)


## Shared release data and offline course

Javadoc generates the API catalog; atlas and example sources generate the asset
and project catalogs. Run `scripts/release-catalogs.py` after documentation
metadata generation. `--check`, `--studio` and `--online-ide` verify consumer
snapshots without requiring a particular checkout layout. `--archive` creates
an offline artifact used by Studio's template synchronizer.

Build the tutorial/Spielwerkstatt pack with:

```sh
python3 scripts/build-course-pack.py --curriculum /path/to/hyperbook-informatik \
  --output target/scratch-to-java-course.zip
```

See `compatibility/portable-project.md`, `compatibility/behavioral-checks.md`
and `course/` for transfer/test formats, teacher notes and the pending pilot form.
The canonical behavioral check runs unchanged in desktop JUnit and Chromium.
