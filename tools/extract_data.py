#!/usr/bin/env python3
"""Extract legacy app data into JSON for com.moons.dream."""
import json
import re
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "moons-dream" / "app" / "src" / "main"
ASSETS = OUT / "assets"
DRAWABLE = OUT / "res" / "drawable-nodpi"

DREAM_RESULT = ROOT / "Dream_120827" / "app" / "src" / "main" / "java" / "Js" / "Dream" / "Result.java"
LINE_ACTIVITY = ROOT / "line_120827" / "app" / "src" / "main" / "java" / "js" / "Line" / "LineActivity.java"
LINE_RESULT = ROOT / "line_120827" / "app" / "src" / "main" / "java" / "js" / "Line" / "LineResultActivity.java"
LINE_DRAWABLES = ROOT / "line_120827" / "app" / "src" / "main" / "res" / "drawable-hdpi"
TOJEONG_RESULT = ROOT / "tojeong_130124" / "app" / "src" / "main" / "java" / "js" / "tojeong" / "Result.java"
TOJEONG_ACTIVITY = ROOT / "tojeong_130124" / "app" / "src" / "main" / "java" / "js" / "tojeong" / "TojeongActivity.java"


def extract_java_string_array(content: str, marker: str) -> list[str]:
    start = content.index(marker)
    start = content.index("{", start) + 1
    end = content.index("};", start)
    block = content[start:end]
    return re.findall(r'"((?:[^"\\]|\\.)*)"', block, re.DOTALL)


def extract_dreams() -> list[dict]:
    content = DREAM_RESULT.read_text(encoding="utf-8")
    entries = extract_java_string_array(content, "private String[] Dream_Str")
    seen = set()
    dreams = []
    for text in entries:
        if text in seen:
            continue
        seen.add(text)
        dash = text.find("-")
        if dash >= 0:
            keyword = text[:dash].strip()
            interpretation = text[dash + 1 :].strip()
        else:
            keyword = text.strip()
            interpretation = ""
        dreams.append({"keyword": keyword, "interpretation": interpretation, "fullText": text})
    return dreams


def parse_line_image_map(content: str) -> dict[int, str]:
    mapping = {}
    for m in re.finditer(
        r"case\s+(\d+):.*?setBackgroundResource\(R\.drawable\.(\w+)\)",
        content,
        re.DOTALL,
    ):
        mapping[int(m.group(1))] = m.group(2)
    return mapping


def extract_lines() -> list[dict]:
    act = LINE_ACTIVITY.read_text(encoding="utf-8")
    res = LINE_RESULT.read_text(encoding="utf-8")
    titles = extract_java_string_array(act, "private String[] Line_Str")
    bodies = extract_java_string_array(res, "private String[] Line_Str")
    image_map = parse_line_image_map(res)
    lines = []
    for i, title in enumerate(titles):
        body = bodies[i] if i < len(bodies) else title
        drawable = image_map.get(i)
        image_res = f"line_{drawable}" if drawable else None
        lines.append({"id": i, "title": title.split("\n")[0], "body": body, "imageRes": image_res})
    return lines


def decode_java_string(s: str) -> str:
    return s.replace("\\n", "\n").replace('\\"', '"').replace("\\\\", "\\")


def extract_tojeong_fortunes() -> dict[str, str]:
    content = TOJEONG_RESULT.read_text(encoding="utf-8")
    fortunes = {}
    for m in re.finditer(
        r'equalsIgnoreCase\("(\d{3})"\)[\s\S]*?m_sTotal\.setText\("((?:\\.|[^"\\])*)"\)',
        content,
    ):
        code = m.group(1)
        if code not in fortunes:
            fortunes[code] = decode_java_string(m.group(2))
    return fortunes


def extract_set_month(content: str) -> dict[str, int]:
    start = content.index("private void setMonth")
    end = content.index("private void setYear", start)
    block = content[start:end]
    mapping = {}
    current = None
    for line in block.splitlines():
        cm = re.match(r"\s*case\s+(\d+):", line)
        if cm:
            current = cm.group(1)
        am = re.match(r"\s*m_nMonth\s*=\s*(\d+);", line)
        if am and current is not None:
            mapping[current] = int(am.group(1))
    return mapping


def extract_set_day(content: str) -> dict[str, dict[str, int]]:
    start = content.index("private void setDay")
    end = content.index("private void setMonth", start)
    block = content[start:end]
    result: dict[str, dict[str, int]] = {}
    for m in re.finditer(
        r"case\s+(\d+):\s*\n\s*switch\(day\)\s*\{(.*?)\n\s*\}\s*\n\s*break;",
        block,
        re.DOTALL,
    ):
        month = m.group(1)
        day_block = m.group(2)
        days: dict[str, int] = {}
        day_case = None
        for line in day_block.splitlines():
            cm = re.match(r"\s*case\s+(\d+):", line)
            if cm:
                day_case = cm.group(1)
            am = re.match(r"\s*m_nDay\s*=\s*(\d+);", line)
            if am and day_case:
                days[day_case] = int(am.group(1))
        result[month] = days
    leap = re.search(r"case\s+31:[\s\S]*?m_nDay\s*=\s*(\d+);", block)
    if leap:
        val = int(leap.group(1))
        result["31"] = {str(d): val for d in range(1, 32)}
    return result


def copy_line_images(lines: list[dict]) -> None:
    DRAWABLE.mkdir(parents=True, exist_ok=True)
    used = set()
    for item in lines:
        res = item.get("imageRes")
        if not res:
            continue
        src_name = res.replace("line_", "")
        src = LINE_DRAWABLES / f"{src_name}.jpg"
        if src.exists():
            shutil.copy2(src, DRAWABLE / f"{res}.jpg")
            used.add(res)
    # app icon from dream
    icon_src = ROOT / "Dream_120827" / "app" / "src" / "main" / "res" / "drawable-mdpi" / "icon.png"
    if icon_src.exists():
        for dpi in ["mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"]:
            d = OUT / "res" / f"mipmap-{dpi}"
            d.mkdir(parents=True, exist_ok=True)
            shutil.copy2(icon_src, d / "ic_launcher.png")
            shutil.copy2(icon_src, d / "ic_launcher_round.png")
    print(f"Copied {len(used)} line images")


def main():
    ASSETS.mkdir(parents=True, exist_ok=True)

    dreams = extract_dreams()
    (ASSETS / "dreams.json").write_text(json.dumps(dreams, ensure_ascii=False), encoding="utf-8")
    print(f"dreams: {len(dreams)} entries")

    lines = extract_lines()
    (ASSETS / "lines.json").write_text(json.dumps(lines, ensure_ascii=False), encoding="utf-8")
    print(f"lines: {len(lines)} entries")

    tojeong_content = TOJEONG_ACTIVITY.read_text(encoding="utf-8")
    tables = {
        "month": extract_set_month(tojeong_content),
        "day": extract_set_day(tojeong_content),
    }
    (ASSETS / "tojeong_tables.json").write_text(
        json.dumps(tables, ensure_ascii=False, indent=2), encoding="utf-8"
    )

    fortunes = extract_tojeong_fortunes()
    (ASSETS / "tojeong_fortunes.json").write_text(json.dumps(fortunes, ensure_ascii=False), encoding="utf-8")
    print(f"tojeong fortunes: {len(fortunes)} codes, day months: {len(tables['day'])}")

    copy_line_images(lines)
    print("Done.")


if __name__ == "__main__":
    main()
