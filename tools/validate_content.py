#!/usr/bin/env python3
"""Validates the bundled HSK curriculum JSON files."""
import json
import sys
from pathlib import Path

ASSETS = Path(__file__).resolve().parent.parent / "app/src/main/assets/content"
ok = True
total_words = total_convs = total_stories = 0

for level in range(1, 6):
    path = ASSETS / f"hsk{level}.json"
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except Exception as e:
        print(f"hsk{level}.json: INVALID JSON -> {e}")
        ok = False
        continue

    if data.get("level") != level:
        print(f"hsk{level}.json: level field mismatch")
        ok = False

    # words
    words = data.get("words", [])
    ids = [w.get("id") for w in words]
    dupes = {i for i in ids if ids.count(i) > 1}
    if dupes:
        print(f"hsk{level}.json: duplicate word ids {dupes}")
        ok = False
    for w in words:
        for field in ("hanzi", "pinyin", "meaning"):
            if not w.get(field):
                print(f"hsk{level}.json: word {w.get('id')} missing '{field}'")
                ok = False
        for i, seg in enumerate(w.get("exampleSegments", [])):
            if not seg:
                print(f"hsk{level}.json: word {w.get('id')} empty segment at {i}")
                ok = False
    total_words += len(words)

    # conversations
    convs = data.get("conversations", [])
    for c in convs:
        if not c.get("lines"):
            print(f"hsk{level}.json: conversation {c.get('id')} has no lines")
            ok = False
        for line in c.get("lines", []):
            for field in ("speaker", "hanzi", "pinyin", "translation"):
                if not line.get(field):
                    print(f"hsk{level}.json: conversation {c.get('id')} line missing '{field}'")
                    ok = False
    total_convs += len(convs)

    # stories
    stories = data.get("stories", [])
    for s in stories:
        if not s.get("sentences"):
            print(f"hsk{level}.json: story {s.get('id')} has no sentences")
            ok = False
        for q in s.get("questions", []):
            opts = q.get("options", [])
            if len(opts) != 4:
                print(f"hsk{level}.json: story {s.get('id')} question needs 4 options, has {len(opts)}")
                ok = False
            if not (0 <= q.get("answerIndex", -1) < len(opts)):
                print(f"hsk{level}.json: story {s.get('id')} bad answerIndex")
                ok = False
            if len(q.get("optionsPinyin", [])) != len(opts):
                print(f"hsk{level}.json: story {s.get('id')} optionsPinyin length mismatch")
                ok = False
    total_stories += len(stories)

    print(f"hsk{level}.json OK: {len(words)} words, {len(convs)} conversations, {len(stories)} stories")

print(f"\nTOTAL: {total_words} words, {total_convs} conversations, {total_stories} stories")
sys.exit(0 if ok else 1)
