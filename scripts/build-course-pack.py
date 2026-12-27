#!/usr/bin/env python3
"""Build ordinary project starters/checkpoints and offline teaching material.

--curriculum adds the selected Spielwerkstatt checkpoints from an explicit
checkout. The basic seven-tutorial pack needs only this library repository.
"""
import argparse
import json
from pathlib import Path
import re
import zipfile

ROOT = Path(__file__).resolve().parents[1]
LESSONS = [
    ("getting-started", "Stage, Sprite, costume", "Add a rabbit and explain why this.add is needed."),
    ("make-it-walk", "Frames, costumes, timers", "Animate movement without blocking the next frame."),
    ("catch-the-coins", "Score, randomness, collisions", "Catch coins and test when the score changes."),
    ("red-light-green-light", "Messages and shared state", "Coordinate sprites through a broadcast and explain its order."),
    ("guess-the-number", "Input, conditions, feedback", "Read an answer and give useful feedback for several guesses."),
    ("bouncy-hedgehog", "A whole game, then your own pictures", "Bounce the hedgehog off the trampoline, then swap in the supplied pictures."),
    ("dodge-the-rocks", "Stages and game over", "Switch stages when a collision ends the game."),
]
SELECTED = {
    "spielwerkstatt": "Spielwerkstatt: Start",
    "spielwerkstatt-ef-02-variablen": "Spielwerkstatt: nach Variablen und Datentypen",
    "spielwerkstatt-ef-05-felder": "Spielwerkstatt: nach Feldern",
    "spielwerkstatt-q-07-testen": "Spielwerkstatt: nach Testen und Laufzeit",
}


def checkpoint_sources(folder, lesson):
    """Include the Java files, referenced assets and selectable characters."""
    sources = {p.name: p.read_bytes() for p in sorted(folder.glob("*.java"))}
    if "Main.java" not in sources:
        raise ValueError(f"Missing Main.java in {folder}")
    assets = {lesson / "assets/lizenz.txt"}
    for source in sources.values():
        for name in re.findall(r'"(assets/[^"\n]+)"', source.decode("utf-8")):
            path = lesson / name
            if ".." in path.parts[len(lesson.parts):]:
                raise ValueError(f"Invalid asset path: {name}")
            if path.is_file():
                assets.add(path)
            elif path.is_dir():
                assets.update(path.glob("*/sprite-sheet.png"))
    for path in sorted(assets):
        sources[path.relative_to(lesson).as_posix()] = path.read_bytes()
    return sources


def start_class(files):
    candidates = []
    for name, source in files.items():
        if not name.endswith(".java"):
            continue
        source = source.decode("utf-8")
        for kind in ("Window", "Stage"):
            match = re.search(r"\bclass\s+(\w+)\s+extends\s+" + kind + r"\b", source)
            if match:
                candidates.append((0 if kind == "Window" else 1, match[1]))
        if re.search(r"\bvoid\s+main\s*\(", source):
            candidates.append((2, Path(name).stem))
    return min(candidates)[1] if candidates else ""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--curriculum", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    version = json.loads((ROOT / "catalogs/examples.json").read_text())["libraryVersion"]
    projects, files = [], {}

    def add(identifier, title, sources, lesson, checkpoint, flavour="standard", metadata=None):
        path = "projects/" + identifier
        settings = {"version": 1, "portableVersion": 1,
                    "flavour": flavour, "startStage": start_class(sources), "lesson": lesson,
                    "checkpoint": checkpoint, "sourceEnvironment": "studio",
                    "externalDependencies": [], **(metadata or {}), "libraryVersion": version}
        for name, content in sources.items():
            files[path + "/" + name] = content
        files[path + "/.scratch4j/project.json"] = (json.dumps(settings, ensure_ascii=False, indent=2) + "\n").encode()
        test_classes = [Path(name).stem for name, source in sources.items()
                        if name.endswith(".java") and re.search(rb"@Test\b", source)]
        if test_classes:
            files[path + "/.scratch4j/checks.json"] = (json.dumps({
                "schemaVersion": 1, "mode": "logic", "classes": test_classes}, indent=2) + "\n").encode()
        projects.append({"path": path, "title": title, "lesson": lesson, "checkpoint": checkpoint, "flavour": flavour})

    previous = {"MyStage.java": b'import org.openpatch.scratch.*;\npublic class MyStage extends Stage {\n'
                b'  public MyStage() { }\n'
                b'  // TODO: create a Sprite, add its bunny1_stand costume, then add it to this stage.\n'
                b'  public static void main(String[] args) {\n'
                b'    Window myWindow = new Window(480, 360);\n'
                b'    myWindow.setStage(new MyStage());\n'
                b'  }\n}\n'}
    for index, (lesson, concepts, task) in enumerate(LESSONS, 1):
        folder = ROOT / "docs/archives" / (lesson + "-100")
        checkpoint = {p.relative_to(folder).as_posix(): p.read_bytes() for p in sorted(folder.rglob("*"))
                      if p.is_file() and "+libs" not in p.relative_to(folder).parts and p.suffix not in {".class", ".ctxt"}}
        starter = dict(previous)
        if lesson == "bouncy-hedgehog":
            folder = ROOT / "docs/archives/bouncy-hedgehog"
            starter = {p.relative_to(folder).as_posix(): p.read_bytes() for p in sorted(folder.rglob("*"))
                       if p.is_file() and "+libs" not in p.relative_to(folder).parts and p.suffix not in {".class", ".ctxt"}}
        task_text = ("# " + str(index) + ". " + lesson + "\n\nConcepts: " + concepts + "\n\n" + task
                     + "\n\nStart from the previous project and adapt it, or compare the supplied checkpoint."
                     + "\n\nReflection: What changed? What evidence shows it works? Why did you choose this approach?"
                     + "\n\nSave a ZIP, reopen it in the other environment, and record one compatibility observation.\n")
        starter["TASK.md"] = task_text.encode()
        add(f"{index:02}-{lesson}-starter", lesson + " — starter", starter, lesson, "starter")
        checkpoint["TASK.md"] = task_text.encode()
        add(f"{index:02}-{lesson}-checkpoint", lesson + " — checkpoint", checkpoint, lesson, "complete")
        previous = checkpoint
        files["lessons/" + lesson + ".md"] = (ROOT / "docs/book/tutorials" / (lesson + ".md")).read_bytes()

    if args.curriculum:
        lesson = args.curriculum / "book/projekte/spielwerkstatt"
        starter = args.curriculum / "archives/spielwerkstatt"
        settings = json.loads((starter / ".scratch4j/project.json").read_text())
        for identifier, title in SELECTED.items():
            folder = starter if identifier == "spielwerkstatt" else args.curriculum / "quellen/spielwerkstatt" / identifier
            sources = checkpoint_sources(folder, lesson)
            sources["TASK.md"] = ("# Spielwerkstatt\n\nChoose one mechanic from the chapter or invent your own."
                "\n\nKeep the Entwicklertagebuch: What changed? How did you test it? Why this approach?"
                "\n\nThe original reflection questions are retained in lessons/spielwerkstatt.\n").encode()
            metadata = {key: settings[key] for key in ("startStage", "startFile", "pixelArt")}
            metadata["desktopFiles"] = [name for name in settings["desktopFiles"] if name in sources]
            add(identifier, title, sources, "spielwerkstatt", identifier, "nrw", metadata)
        for page in sorted(lesson.glob("*.md*")):
            files["lessons/spielwerkstatt/" + page.name] = page.read_bytes()

    manifest = {"schemaVersion": 1, "id": "scratch-to-java", "libraryVersion": version,
                "javaLibraryMinimum": 17, "javaStudio": 25, "projects": projects}
    files[".scratch4j/course.json"] = (json.dumps(manifest, ensure_ascii=False, indent=2) + "\n").encode()
    for name in ("teacher-notes.md", "assessment.md", "pilot.md"):
        files[name] = (ROOT / "course" / name).read_bytes()
    files["README.md"] = (b"# Scratch to Java course pack\n\n"
        b"Open this ZIP using Studio's Import course pack command. Projects are ordinary Java folders.\n"
        b"Studio copies its bundled standard/NRW library into each project; no downloads are needed.\n"
        b"Other Java IDEs need Scratch for Java " + version.encode() + b".\n\n"
        b"Starters begin with the previous lesson's project; checkpoints show a complete solution.\n"
        b"Read TASK.md, teacher-notes.md and assessment.md. Keep the original reflection activities.\n"
        b"Asset license notices are retained in the projects' README files; respect their conditions.\n"
        b"Pilot results have not been collected. Use pilot.md to record actual classroom observations.\n")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(args.output, "w", zipfile.ZIP_DEFLATED) as archive:
        for name, content in sorted(files.items()):
            entry = zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0))
            entry.compress_type = zipfile.ZIP_DEFLATED
            archive.writestr(entry, content)
    print(f"Course pack: {len(projects)} projects / {len(files)} files -> {args.output}")


if __name__ == "__main__":
    main()
