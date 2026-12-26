# Portable Scratch for Java project, version 1

A project ZIP contains ordinary UTF-8 Java source files and real asset files.
Paths use `/`, are relative to the project root, and preserve folders and case.
A single enclosing project folder is accepted. Build output, caches and library
JARs do not belong into it. Codebude's "Export as ZIP" writes such an archive,
and Studio and Codebude open one.

Optional metadata reuses Studio's `.scratch4j/project.json`:

```json
{
  "version": 1,
  "portableVersion": 1,
  "startStage": "Main",
  "startFile": "Main.java",
  "flavour": "standard",
  "libraryVersion": "5.7.0",
  "lesson": "spielwerkstatt",
  "checkpoint": "ef-02-variablen",
  "externalDependencies": [],
  "desktopFiles": ["List.java"],
  "sourceEnvironment": "studio"
}
```

`startStage` names a Stage, Window, or Java main class. `flavour` is `standard`
or `nrw`. Java runs without the metadata, and Codebude leaves it out. NRW desktop
projects still need their course's Abiturklassen (`desktopFiles` lists them).

Compact Java 25 source with `void main()` stays a compact file; Studio's launcher
supports instance and static main methods. Studio also reads the workspace JSON
and the ZIPs with `sourceEnvironment: "browser"` of the older browser editor, and
adds the imports that were implicit there.

Studio rejects archives with unsafe paths, conflicting names, invalid metadata,
unsupported schema versions or too large contents before it changes a project.

The ZIP stores source and assets; it does not certify that arbitrary Java code
works in both environments. Read the compiler's messages after the transfer, and
keep a saved copy.
