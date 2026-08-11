#!/usr/bin/env python3
"""Automated lesson smoke-driver for Immersive Chinese on WayDroid.

Plays HSK1 lesson 1 to completion, answering exercises correctly using the
bundled curriculum JSON (Choice lookups, TapPairs matching, BuildSentence
segment ordering, Speak via pinyin typing fallback). Resilient to the other
tool stealing foreground: re-brings the app up and re-enters the lesson.

Exit codes: 0 = lesson completed, 2 = out of hearts (partial), 3 = stalled.
"""
import json
import re
import subprocess
import sys
import time
import unicodedata

ADB = ["adb", "-s", "192.168.240.112:5555"]
PKG = "com.antinormies.immersivechinese"

# ---------- curriculum knowledge (HSK1 lesson 1 = first 10 words) ----------
content = json.load(open("app/src/main/assets/content/hsk1.json"))
all_words = content["words"]
lesson_words = all_words[:10]
hanzi2word = {w["hanzi"]: w for w in lesson_words}
meaning2hanzi = {}
for w in lesson_words:
    meaning2hanzi.setdefault(w["meaning"], w["hanzi"])
ALL_HANZI = set(w["hanzi"] for w in all_words)
ALL_MEANINGS = set(w["meaning"] for w in all_words)

# every pinyin that can appear in a Speak exercise (words + conversation lines)
def strip_tones(s):
    return "".join(
        ch for ch in unicodedata.normalize("NFD", s)
        if unicodedata.category(ch) != "Mn"
    )


KNOWN_PINYIN = set()
for w in all_words:
    KNOWN_PINYIN.add(strip_tones(w["pinyin"]))
    if w.get("examplePinyin"):
        KNOWN_PINYIN.add(strip_tones(w["examplePinyin"]))
for c in content["conversations"]:
    for ln in c["lines"]:
        KNOWN_PINYIN.add(strip_tones(ln["pinyin"]))

PINYIN_CHARS = set("abcdefghijklmnopqrstuvwxyzāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜü ")


def is_pinyin_text(t):
    """True if t is pure pinyin (letters + tones + spaces only) AND matches a known pinyin."""
    if not t or len(t) < 2:
        return False
    if any(ch not in PINYIN_CHARS for ch in t):
        return False
    return strip_tones(t) in KNOWN_PINYIN


def sh(*args, **kw):
    return subprocess.run(ADB + list(args), capture_output=True, text=True, **kw).stdout


def focused_ok():
    out = sh("shell", "dumpsys", "window")
    return PKG in re.search(r"mCurrentFocus=([^\n]*)", out).group(1) if re.search(r"mCurrentFocus=([^\n]*)", out) else False


def bring_up():
    if not focused_ok():
        sh("shell", "am", "start", "-n", f"{PKG}/.MainActivity")
        time.sleep(2.0)


def dump_nodes():
    sh("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = sh("shell", "cat", "/sdcard/ui.xml")
    out = []
    for m in re.finditer(r"<node[^>]*/?>", xml):
        tag = m.group(0)
        t = re.search(r'text="([^"]*)"', tag)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if not t or not b:
            continue
        text = t.group(1).replace("&amp;", "&").replace("&quot;", '"').replace("&#39;", "'")
        x1, y1, x2, y2 = map(int, b.groups())
        if text.strip():
            out.append((text, (x1 + x2) // 2, (y1 + y2) // 2))
    return out


def find(nodes, needle):
    for t, x, y in nodes:
        if needle in t:
            return t, x, y
    return None


def tap(x, y):
    sh("shell", "input", "tap", str(x), str(y))
    time.sleep(0.9)


def tap_text(nodes, needle):
    hit = find(nodes, needle)
    if not hit:
        return False
    tap(hit[1], hit[2])
    return True


def log(msg):
    print(f"[{time.strftime('%H:%M:%S')}] {msg}", flush=True)


def tap_lesson_node(nodes):
    """On the home path, tap the first lesson node (circle above its title)."""
    hit = find(nodes, "First greetings")
    if not hit:
        return False
    _, x, y = hit
    tap(x, y - 48)
    time.sleep(2.0)
    return True


def pick_meaning_option(nodes, target_meaning):
    """Tap the option chip whose text equals target_meaning."""
    for t, x, y in nodes:
        if t in ALL_MEANINGS and t == target_meaning:
            tap(x, y)
            return True
    return False


def pick_hanzi_option(nodes, target_hanzi):
    for t, x, y in nodes:
        if t in ALL_HANZI and t == target_hanzi:
            tap(x, y)
            return True
    return False


def handle_build(nodes):
    """Tap chips in the order they appear in the target example, then Check."""
    # find target word: the lesson word whose exampleSegments best overlap chips
    chips = [t for t, _, _ in nodes if t in ALL_HANZI]
    best_word, best_overlap = None, -1
    for w in lesson_words:
        segs = w.get("exampleSegments") or []
        if not segs:
            continue
        ov = sum(min(chips.count(s), segs.count(s)) for s in set(segs))
        if ov > best_overlap:
            best_overlap, best_word = ov, w
    if not best_word:
        return False
    segs = best_word["exampleSegments"]
    # order segments by position in the example sentence
    example = best_word["example"]
    ordered = sorted(segs, key=lambda s: example.index(s) if s in example else 999)
    # tap chips: repeatedly find the next needed segment still on screen
    built = []
    guard = 0
    while len(built) < len(segs) and guard < 30:
        guard += 1
        need = ordered[len(built)]
        if not pick_hanzi_option(nodes, need):
            return False  # chip gone from screen; re-dump on next loop
        built.append(need)
        nodes = dump_nodes()
    tap_text(nodes, "Check")
    return True


def handle_pairs(nodes):
    """Tap hanzi tile then its meaning tile for each of the first 3 words."""
    for w in lesson_words[:3]:
        if not pick_hanzi_option(nodes, w["hanzi"]):
            return False
        nodes = dump_nodes()
        if not pick_meaning_option(nodes, w["meaning"]):
            return False
        nodes = dump_nodes()
    return True


def handle_speak(nodes):
    """Expand the 'type it instead' fallback."""
    return tap_text(nodes, "Can't speak? Type it instead")


def solve_speak(nodes):
    """Type the on-screen pinyin into the fallback field and press OK until accepted."""
    pinyin = None
    for t, _, _ in nodes:
        if is_pinyin_text(t):
            pinyin = t
            break
    if not pinyin:
        return False
    attempts = 0
    target_typed = strip_tones(pinyin)
    while attempts < 4:
        attempts += 1
        # focus the field (tap its placeholder) and type, verifying it landed
        ph = find(nodes, "Type")
        if not ph:
            return False
        tap(ph[1], ph[2])
        time.sleep(0.5)
        sh("shell", "input", "text", target_typed.replace(" ", "%s"))
        time.sleep(0.5)
        nodes = dump_nodes()
        if not any(strip_tones(t) == target_typed for t, _, _ in nodes):
            continue  # text didn't land; refocus and retype
        if not tap_text(nodes, "OK"):
            return False
        time.sleep(0.9)
        nodes = dump_nodes()
        joined = " | ".join(t for t, _, _ in nodes)
        if "Continue" in joined:
            return True  # accepted (CORRECT phase)
        if "Not quite" in joined:
            m = re.search(r"the answer is [^()]+ \(([^)]+)\)", joined)
            if not m:
                return False
            target_typed = strip_tones(m.group(1))  # retype the shown answer
    return True  # give up on perfect score; main loop will retry via OK branch


def handle_listen(nodes):
    """ListenChoose: the correct hanzi is the only option among lesson words."""
    hits = [(t, x, y) for t, x, y in nodes if t in hanzi2word]
    if not hits:
        return False
    tap(hits[0][1], hits[0][2])
    return True


def handle_choice_mean(nodes, joined):
    m = re.search(r"What does “(.+?)” mean\?", joined)
    if not m:
        return False
    w = hanzi2word.get(m.group(1))
    if not w:
        return False
    return pick_meaning_option(nodes, w["meaning"])


def handle_choice_hanzi(nodes, joined):
    m = re.search(r"Which character means “(.+?)”\?", joined)
    if not m:
        return False
    hz = meaning2hanzi.get(m.group(1))
    if not hz:
        return False
    return pick_hanzi_option(nodes, hz)


def main():
    max_iters = 220
    stall = 0
    log("starting lesson drive")
    for i in range(max_iters):
        bring_up()
        nodes = dump_nodes()
        joined = " | ".join(t for t, _, _ in nodes)
        acted = False

        if "Lesson complete!" in joined:
            log("LESSON COMPLETE")
            return 0
        if "Out of hearts" in joined:
            tap_text(nodes, "Back to path")
            log("OUT OF HEARTS (partial)")
            return 2
        if "Tap to reveal" in joined:
            acted = tap_text(nodes, "Tap to reveal")
        elif "Got it!" in joined:
            acted = tap_text(nodes, "Got it!")
        elif "Continue" in joined:
            acted = tap_text(nodes, "Continue")
        elif "Make a sentence" in joined:
            acted = handle_build(nodes)
        elif "Match the pairs" in joined:
            acted = handle_pairs(nodes)
        elif "Can't speak? Type it instead" in joined:
            acted = handle_speak(nodes)
        elif "Say this word" in joined and "OK" in joined:
            acted = solve_speak(nodes)
        elif "What did you hear?" in joined:
            acted = handle_listen(nodes)
        elif handle_choice_mean(nodes, joined):
            acted = True
        elif handle_choice_hanzi(nodes, joined):
            acted = True
        elif "Check" in joined:
            acted = tap_text(nodes, "Check")
        elif "First greetings" in joined and "Learn" in joined:
            # home screen — (re)enter the lesson
            acted = tap_lesson_node(nodes)
            log("entering lesson 1")
        else:
            acted = False

        if i % 12 == 0:
            log("iter %d at: %s" % (i, joined[:90]))

        if acted:
            stall = 0
        else:
            stall += 1
            if stall >= 3:
                log("STALLED at: " + joined[:160])
                return 3
    log("MAX ITERATIONS REACHED")
    return 3


if __name__ == "__main__":
    sys.exit(main())
