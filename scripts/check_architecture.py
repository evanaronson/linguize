#!/usr/bin/env python3
"""Check production Kotlin against the boundaries in docs/architecture.md: which layers a
file imports, and that UI code takes its animations from ui/motion and its colours, sizes,
radii and alphas from ui/theme.

This is an import and call guard, not a Kotlin compiler or a transitive dependency analyzer.
It deliberately treats ui as one layer: hosts may share controls and localized text.
"""

from __future__ import annotations

import argparse
from collections.abc import Collection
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
# Layers that draw, and the one place among them that may say how things move and how they look.
DRAWING_LAYERS = {"ui", "menu", "accessibility"}
MOTION_PACKAGE = ("ui", "motion")
THEME_PACKAGE = ("ui", "theme")
TYPE_ARGUMENTS = r"[ \t]*(?:<[\w\s.,<>?*]+>)?[ \t]*"
RAW_SPEC = re.compile(
    r"(?<!fun )\b(tween|spring|snap|keyframes|TweenSpec|SpringSpec|KeyframesSpec|infiniteRepeatable)"
    + TYPE_ARGUMENTS + r"[({]")
ANIMATED_CALL = re.compile(r"(?<!fun )\b(AnimatedVisibility|Crossfade|animate\w*AsState)" + TYPE_ARGUMENTS + r"\(")
CHARACTER = re.compile(r"'(?:\\u\w{4}|\\.|[^'\\\n])'")
NAMED_ARGUMENT = re.compile(r"\s*(\w+)\s*=(?!=)")
# Padding and gaps stay plain numbers in the code, as long as they are one of these.
SPACING = {0, 1, 2, 3, 4, 6, 8, 10, 12, 14, 16, 18, 20, 24, 32, 40, 48, 56, 64, 96}
NUMBER = r"(?<![\w.])(\d*\.?\d+)f?"
DP = re.compile(r"\(\s*-\s*(?P<below>\d*\.?\d+)f?\s*\)\.dp\b|(?<![\w.])(?P<value>\d*\.?\d+)f?\.dp\b")
NEGATED = re.compile(r"[(,=]\s*-\s*$")
# A value only this file uses, given a name at its top.
NAMED_DP = re.compile(r"(?m)^private val \w+(?:: Dp)? = \(?-?[\d.]+f?\)?\.dp[ \t]*$")
RAW_COLOR = re.compile(r"\bColor\(\s*0[xX]")
ALPHA_CALL = re.compile(r"\.(copy|alpha)\(")
SHAPE_CALL = re.compile(r"\bRoundedCornerShape\(")
CALLEE = re.compile(r"(\w+)\s*$")
# An argument, or a parameter with its default ("size: Dp = 20.dp").
NAMED_VALUE = re.compile(r"\s*(\w+)\s*(?::[^=(]*)?=(?!=)")
LOCAL_VALUE = re.compile(r"\bval\s+(\w+)\s*(?::[^=]*)?=(?!=)")
SIZE_CALL = re.compile(r"(?:required|default)?(?:min)?(?:size|width|height)(?:In)?|dpSize|border|borderStroke|stroke|shadow", re.I)
SIZE_NAME = re.compile(r"\w*(?:size|width|height|radius|stroke|thickness|elevation)", re.I)
DECLARATION = re.compile(r"^\s*(package|import)\s+([\w.*]+)(?:\s+as\s+\w+)?\s*;?\s*$")

# Files with colours, alphas, radii and sizes of their own, from before ui/theme/Dimensions.kt:
# to be converted, never added to. One that has none left must leave the list.
UNCONVERTED = frozenset((
    # The popup.
    "ui/card/FloatingCard.kt",
    "ui/card/HighlightedText.kt",
    "ui/card/ReplyingTo.kt",
    # Explanations, meaning and lessons.
    "ui/card/Clarify.kt",
    "ui/card/Explanation.kt",
    "ui/card/Understanding.kt",
    "ui/teachme/TeachMe.kt",
    "ui/tonecheck/LandingDetails.kt",
    # Chat.
    "ui/chat/ChatChrome.kt",
    "ui/chat/ChatMessages.kt",
    # Words, patterns and languages.
    "ui/language/LanguageSwitch.kt",
    "ui/language/LanguagesScreen.kt",
    "ui/language/catalog/LanguageIcon.kt",
    "ui/patterns/PatternDetailScreen.kt",
    "ui/patterns/PatternsScreen.kt",
    "ui/words/WordDecks.kt",
    "ui/words/WordDetailScreen.kt",
    "ui/words/WordsScreen.kt",
    # Progress, time, conjugations, translations and per-app voice.
    "ui/appvoice/AppVoiceChip.kt",
    "ui/conjugations/ConjugationsScreen.kt",
    "ui/progress/ProgressScreen.kt",
    "ui/reliance/TranslationRelianceScreen.kt",
    "ui/time/SpeedOverTime.kt",
    "ui/time/TimeSpentScreen.kt",
    # Notes.
    "ui/home/NotesScreen.kt",
))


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


def enclosing_calls(code: str, at: int):
    """The calls that hold the position [at] in their arguments, innermost first, up to the
    block it is in: each call's name and the name its argument is passed by, or empty."""
    depth, begin = 0, None
    for index in range(at - 1, -1, -1):
        character = code[index]
        if character in ")]}":
            depth += 1
        elif character in "([{" and depth:
            depth -= 1
        elif character == "{":
            return
        elif character == "(":
            callee = CALLEE.search(code, max(0, index - 80), index)
            named = NAMED_VALUE.match(code[index + 1 if begin is None else begin:at])
            yield callee.group(1) if callee else "", named.group(1) if named else ""
            at, begin = index, None
        elif character == "," and not depth and begin is None:
            begin = index + 1


def is_size(code: str, at: int, calls: list[tuple[str, str]]) -> bool:
    """Whether the literal at [at], in [calls], says how large something is, rather than how far apart things are."""
    # A Spacer's size is a gap.
    if any(callee == "Spacer" for callee, _ in calls):
        return False
    local = LOCAL_VALUE.search(code, code.rfind("\n", 0, at) + 1, at)
    return (local is not None and SIZE_NAME.fullmatch(local.group(1)) is not None) or any(
        SIZE_CALL.fullmatch(callee) or SIZE_NAME.fullmatch(argument) for callee, argument in calls)


def design_errors(source: str):
    """Colours, alphas, radii and sizes written here as numbers, and spacing off the scale."""
    code = NAMED_DP.sub(lambda line: " " * len(line.group()), code_only(source))
    for call in RAW_COLOR.finditer(code):
        yield call.start(), "Color(0x…): colours belong in ui/theme/Theme.kt; use one by name"
    for call in ALPHA_CALL.finditer(code):
        for argument in arguments(code, call.end()):
            named = NAMED_ARGUMENT.match(argument)
            if call.group(1) == "copy" and (named is None or named.group(1) != "alpha"):
                continue
            # 0 and 1 aren't a strength: nothing of the colour, and all of it.
            if any(float(number) not in (0, 1) for number in re.findall(NUMBER, argument)):
                yield call.start(), "an alpha as a number; use one of Alphas (ui/theme/Dimensions.kt)"
    for call in SHAPE_CALL.finditer(code):
        if any(float(number) for argument in arguments(code, call.end()) for number in re.findall(NUMBER, argument)):
            yield call.start(), ("RoundedCornerShape with a number; use one of Radii (ui/theme/Dimensions.kt), "
                                 "or name the radius at the top of this file")
    for literal in DP.finditer(code):
        at, written = literal.start(), literal.group()
        calls = list(enclosing_calls(code, at))
        value = float(literal.group("below") or literal.group("value"))
        if value == 0 or any(callee == "RoundedCornerShape" for callee, _ in calls):
            continue
        if NEGATED.search(code, max(0, at - 20), at):
            written = "-" + written
        if is_size(code, at, calls):
            yield at, f"{written} is a size; use one from ui/theme/Dimensions.kt, or name it at the top of this file"
        elif written.startswith("-") or literal.group("below") or value not in SPACING:
            yield at, f"{written} is off the spacing scale; use a step of it, or name it at the top of this file"


def imported_layer(name: str) -> str | None:
    if not name.startswith(APP_PACKAGE + "."):
        return None
    first = name[len(APP_PACKAGE) + 1:].split(".")[0]
    if first in ("R", "BuildConfig"):
        return "resources"
    return first if first in ALLOWED else "root"


def inspect_file(path: Path, repo: Path, unconverted: Collection[str]) -> list[str]:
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
    if layer in DRAWING_LAYERS:
        problems = [] if package_parts[:2] == MOTION_PACKAGE else list(motion_errors(source))
        if package_parts[:2] != THEME_PACKAGE:
            design = list(design_errors(source))
            if path.relative_to(repo / SOURCE_ROOT / PACKAGE_PATH).as_posix() not in unconverted:
                problems += design
            elif not design:
                errors.append(f"{relative}:1: takes its design from ui/theme now; remove it from UNCONVERTED in the guard")
        for offset, problem in sorted(problems):
            line = source.count("\n", 0, offset) + 1
            errors.append(f"{relative}:{line}: {problem}")
    return errors


def check(repo: Path, unconverted: Collection[str] = ()) -> tuple[int, list[str]]:
    """The number of files and what is wrong in them. [unconverted] files may still have their
    own colours and sizes, and must: one that no longer has any is to leave that list."""
    root = repo / SOURCE_ROOT / PACKAGE_PATH
    files = sorted(root.rglob("*.kt"))
    if not files:
        return 0, [f"{SOURCE_ROOT / PACKAGE_PATH}: no Kotlin sources found"]
    errors = [error for path in files for error in inspect_file(path, repo, unconverted)]
    errors += [f"{SOURCE_ROOT / PACKAGE_PATH / name}:1: no such file; remove it from UNCONVERTED in the guard"
               for name in sorted(unconverted) if not (root / name).is_file()]
    return len(files), errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1], help="repository root")
    args = parser.parse_args()
    count, errors = check(args.root.resolve(), UNCONVERTED)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(f"Architecture check passed: {count} Kotlin files respect the package boundaries, and take their motion "
          "from ui/motion and their design from ui/theme"
          + (f" ({len(UNCONVERTED)} files still to convert)." if UNCONVERTED else "."))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
