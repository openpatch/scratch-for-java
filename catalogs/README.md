# Release catalogs

The doclet supplies public overloads, parameter names and documentation.
Availability comes from the `@desktop-only` tag: what has it does not work in
Codebude, the IDE in the browser. Translation
overrides use stable identifiers: documentation group plus erased parameters.
Do not overwrite translated descriptions when regenerating English Javadoc.

Generate after the doclet. Pass Studio's path to synchronize its committed snapshot:

    ./scripts/reference-docs.sh
    python3 scripts/release-catalogs.py --studio /path/to/studio
    python3 scripts/release-catalogs.py --check --studio /path/to/studio

The same JSON is distributed in the library JAR, documentation and
Studio. Codebude builds its reference from it. Example entries include checksums for source and asset files.
The --archive option packages those ordinary files:

    python3 scripts/release-catalogs.py --archive target/scratch-catalogs.zip

Studio can update templates from the release artifact without a sibling checkout:

    python3 scripts/sync-templates.py --artifact /path/to/scratch-catalogs.zip --check

Older libraries can use local source JARs. Without source metadata, Studio filters
the current descriptions against the project's actual public binary signatures.
No network request or class initialization is needed to select help.

CI checks that the committed catalogs are current.
