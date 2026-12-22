#!/usr/bin/env python3
"""Check production Kotlin against the boundaries in docs/architecture.md: which layers a
file imports, and that UI code takes its animations from ui/motion.

This is an import and call guard, not a Kotlin compiler or a transitive dependency analyzer.
It deliberately treats ui as one layer: hosts may share controls and localized text.
"""

from __future__ import annotations

import argparse
from pathlib import Path
import re
import sys


APP_PACKAGE = "com.evanaronson.linguize"
SOURCE_ROOT = Path("app/src/main/java")
PACKAGE_PATH = Path(*APP_PACKAGE.split("."))

# Each layer may import itself and the listed lower layers. Generated resources are
# separate from the composition root so data can use R without depending on App.
ALLOWED = {
    "codec": {"codec"},
    "core": {"core", "codec"},
    "llm": {"llm", "core", "codec"},
    "history": {"history", "core", "codec"},
    "data": {"data", "core", "codec", "llm", "resources"},
    "root": {"root", "core", "codec", "llm", "history", "data", "resources"},
    "ui": {"ui", "root", "core", "codec", "llm", "history", "data", "resources"},
    "menu": {"menu", "ui", "root", "core", "codec", "llm", "history", "data", "resources"},
    "accessibility": {"accessibility", "ui", "root", "core", "codec", "llm", "history", "data", "resources"},
}
ANDROID_PACKAGES = ("android", "androidx", "com.android", "kotlinx.coroutines.android")
# Layers that draw, and the one place among them that may say how things move.
MOTION_LAYERS = {"ui", "menu", "accessibility"}
MOTION_PACKAGE = ("ui", "motion")
TYPE_ARGUMENTS = r"[ \t]*(?:<[\w\s.,<>?*]+>)?[ \t]*"
RAW_SPEC = re.compile(
    r"(?<!fun )\b(tween|spring|snap|keyframes|TweenSpec|SpringSpec|KeyframesSpec|infiniteRepeatable)"
    + TYPE_ARGUMENTS + r"[({]")
ANIMATED_CALL = re.compile(r"(?<!fun )\b(AnimatedVisibility|Crossfade|animate\w*AsState)" + TYPE_ARGUMENTS + r"\(")
CHARACTER = re.compile(r"'(?:\\u\w{4}|\\.|[^'\\\n])'")
NAMED_ARGUMENT = re.compile(r"\s*(\w+)\s*=(?!=)")
DECLARATION = re.compile(r"^\s*(package|import)\s+([\w.*]+)(?:\s+as\s+\w+)?\s*;?\s*$")


def declarations(source: str):
    """Read header declarations, ignoring comments (including nested Kotlin comments).

    Stop at the first code declaration, so import-looking lines in a function, KDoc
    example or a raw string body cannot be mistaken for actual imports.
    """
    depth = 0
    for number, line in enumerate(source.splitlines(), 1):
        clean = []
        index = 0
        while index < len(line):
            pair = line[index:index + 2]
            if pair == "/*":
                depth += 1
                index += 2
            elif depth and pair == "*/":
                depth -= 1
                index += 2
            elif depth:
                index += 1
            elif pair == "//":
                break
            else:
                clean.append(line[index])
                index += 1
        content = "".join(clean).strip()
        if not content or content.startswith("@file:"):
            continue
        for segment in content.split(";"):
            segment = segment.strip()
            if not segment:
                continue
            match = DECLARATION.fullmatch(segment)
            if match is None:
                return
            yield number, match.group(1), match.group(2)


def code_only(source: str) -> str:
    """The source with comments, string text, character literals and imports blanked out.

    Every character keeps its place, so offsets and lines still match. Expressions inside
    string templates are code, and stay.
    """
    out = list(source)
    # What encloses the current position: a string's closing quotes, or "}" for a template
    # expression, with the braces still open in it.
    stack: list[list] = []
    index = 0

    def blank(end: int) -> int:
        for at in range(index, min(end, len(source))):
            if source[at] != "\n":
                out[at] = " "
        return end

    while index < len(source):
        if stack and stack[-1][0] != "}":
            quotes = stack[-1][0]
            if source.startswith("${", index):
                index = blank(index + 2)
                stack.append(["}", 0])
            elif source.startswith(quotes, index):
                # A raw string may end in quotes of its own: the last three close it.
                while len(quotes) == 3 and source.startswith(quotes, index + 1):
                    index = blank(index + 1)
                index = blank(index + len(quotes))
                stack.pop()
            else:
                index = blank(index + (2 if quotes == '"' and source[index] == "\\" else 1))
        elif source.startswith("//", index):
            end = source.find("\n", index)
            index = blank(len(source) if end < 0 else end)
        elif source.startswith("/*", index):
            depth, end = 1, index + 2
            while depth and end < len(source):
                pair = source[end:end + 2]
                depth += {"/*": 1, "*/": -1}.get(pair, 0)
                end += 2 if pair in ("/*", "*/") else 1
            index = blank(end)
        elif source[index] == '"':
            quotes = '"""' if source.startswith('"""', index) else '"'
            index = blank(index + len(quotes))
            stack.append([quotes, 0])
        elif literal := CHARACTER.match(source, index):
            index = blank(literal.end())
        else:
            if stack and source[index] == "{":
                stack[-1][1] += 1
            elif stack and source[index] == "}":
                if stack[-1][1] == 0:
                    stack.pop()
                    index = blank(index + 1)
                    continue
                stack[-1][1] -= 1
            index += 1
    return re.sub(r"(?m)^[ \t]*import[ \t].*$", lambda line: " " * len(line.group()), "".join(out))


def arguments(code: str, start: int) -> list[str]:
    """The arguments of a call whose opening parenthesis is just before [start]."""
    found, depth, begin = [], 0, start
    for index in range(start, len(code)):
        if code[index] in "([{":
            depth += 1
        elif code[index] in ")]}":
            if depth == 0:
                return [text for text in (*found, code[begin:index]) if text.strip()]
            depth -= 1
        elif code[index] == "," and depth == 0:
            found.append(code[begin:index])
            begin = index + 1
    return found


def motion_errors(source: str):
    """Animation specs written here, and animations left on the library's default ones."""
    code = code_only(source)
    for call in RAW_SPEC.finditer(code):
        yield call.start(), f"{call.group(1)}: animation specs belong in ui/motion/Motion.kt; use one by name"
    for call in ANIMATED_CALL.finditer(code):
        name = call.group(1)
        # Where each argument may be passed by position.
        wanted = {
            "AnimatedVisibility": {"enter": 2, "exit": 3},
            "Crossfade": {"animationSpec": 2},
            "animateValueAsState": {"animationSpec": 2},
        }.get(name, {"animationSpec": 1})
        passed = set()
        for position, argument in enumerate(arguments(code, call.end())):
            named = NAMED_ARGUMENT.match(argument)
            passed.add(named.group(1) if named else position)
        missing = [argument for argument, position in wanted.items() if not {argument, position} & passed]
        if missing:
            yield call.start(), f"{name} without {' and '.join(missing)}; pass a value from ui/motion/Motion.kt"


def imported_layer(name: str) -> str | None:
    if not name.startswith(APP_PACKAGE + "."):
        return None
    first = name[len(APP_PACKAGE) + 1:].split(".")[0]
    if first in ("R", "BuildConfig"):
        return "resources"
    return first if first in ALLOWED else "root"


def inspect_file(path: Path, repo: Path) -> list[str]:
    relative = path.relative_to(repo)
    package_parts = path.relative_to(repo / SOURCE_ROOT / PACKAGE_PATH).parts[:-1]
    layer = package_parts[0] if package_parts else "root"
    expected_package = ".".join((APP_PACKAGE, *package_parts))
    errors = []
    if layer not in ALLOWED:
        return [f"{relative}:1: unknown layer {layer!r}; define its direction in the guard and docs/architecture.md"]
    found_package = False
    source = path.read_text(encoding="utf-8")
    for line, kind, name in declarations(source):
        if kind == "package":
            found_package = True
            if name != expected_package:
                errors.append(f"{relative}:{line}: package {name}; expected {expected_package} for this directory")
            continue
        if layer in {"codec", "core"} and any(
            name == prefix or name.startswith(prefix + ".") for prefix in ANDROID_PACKAGES
        ):
            errors.append(f"{relative}:{line}: import {name}; {layer} must remain free of Android")
            continue
        target = imported_layer(name)
        if target is not None and target not in ALLOWED[layer]:
            errors.append(f"{relative}:{line}: import {name}; forbidden dependency {layer} -> {target}")
    if not found_package:
        errors.append(f"{relative}:1: missing package declaration in the Kotlin header")
    if layer in MOTION_LAYERS and package_parts[:2] != MOTION_PACKAGE:
        for offset, problem in sorted(motion_errors(source)):
            line = source.count("\n", 0, offset) + 1
            errors.append(f"{relative}:{line}: {problem}")
    return errors


def check(repo: Path) -> tuple[int, list[str]]:
    files = sorted((repo / SOURCE_ROOT / PACKAGE_PATH).rglob("*.kt"))
    if not files:
        return 0, [f"{SOURCE_ROOT / PACKAGE_PATH}: no Kotlin sources found"]
    return len(files), [error for path in files for error in inspect_file(path, repo)]


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1], help="repository root")
    args = parser.parse_args()
    count, errors = check(args.root.resolve())
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(f"Architecture check passed: {count} Kotlin files respect the package boundaries and take their motion from ui/motion.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
