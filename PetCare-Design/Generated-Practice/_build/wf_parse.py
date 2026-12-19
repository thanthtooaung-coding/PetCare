"""Parse walkthrough-10 (low-fidelity wireframes) into frame specs. The walkthrough is the source of truth
for IDs, frame positions and component geometry; the renderer (wf.py) draws from these specs."""
import re, os

DOC = os.path.normpath(os.path.join(os.path.dirname(__file__), "..", "..", "06-Drawing-Preparation",
                                    "walkthrough-10-low-fidelity-wireframes.md"))


def clean_md(s):
    return s.replace("**", "").replace("`", "").strip()


def parse(path=DOC):
    lines = open(path, encoding="utf8").read().splitlines()
    frames, cur, mode = [], None, None
    for i, ln in enumerate(lines):
        m = re.match(r"^#### (\S+) — (.*)$", ln)
        if m:
            cur = dict(key=m.group(1), title=m.group(2), rows=[], derived="Derived screen" in ln, variant="variant" in ln,
                       appbar="", notes="")
            frames.append(cur)
            continue
        if cur is None:
            continue
        m = re.match(r"^Frame at \*\*\((\d+), (\d+)\)\*\*, (\d+) × (\d+)\. Label: \"(.*)\"\.\s*$", ln)
        if m:
            cur.update(x=int(m.group(1)), y=int(m.group(2)), w=int(m.group(3)), h=int(m.group(4)), label=m.group(5))
            continue
        if ln.startswith("**App bar:**"):
            cur["appbar"] = ln[len("**App bar:**"):].strip()
            continue
        if ln.startswith("*States / notes under the frame:*"):
            cur["notes"] = ln[len("*States / notes under the frame:*"):].strip()
            continue
        if ln.startswith("| ") and not ln.startswith("| #") and not ln.startswith("|---"):
            cells = [c.strip() for c in ln.strip().strip("|").split("|")]
            if len(cells) >= 7 and cells[0].isdigit():
                wh = re.match(r"(\d+) × (\d+)", cells[4])
                cur["rows"].append(dict(n=int(cells[0]), comp=cells[1], x=int(cells[2]), y=int(cells[3]),
                                        w=int(wh.group(1)), h=int(wh.group(2)), build=cells[5], dest="|".join(cells[6:]).strip()))
    for fr in frames:
        a = fr["appbar"]
        parts = re.split(r" · \*\*", a)
        fr["bar_text"] = parts[0]
        fr["nav"] = fab = tall = None
        for p in parts[1:]:
            m = re.match(r"Bottom nav:\*\* at y (\d+), \*\*(\w+)\*\* active", p)
            if m:
                fr["nav"] = (int(m.group(1)), m.group(2))
            m = re.match(r"FAB:\*\* (Extended FAB |FAB )\"([^\"]*)\" at \((\d+), (\d+), (\d+) × (\d+)\)", p)
            if m:
                fr["fab"] = dict(ext=m.group(1).startswith("Ext"), label=m.group(2), x=int(m.group(3)), y=int(m.group(4)),
                                 w=int(m.group(5)), h=int(m.group(6)))
            m = re.match(r"Tall frame:\*\* fold line at y 800; gesture bar at y (\d+); pinned bar / nav drawn at the frame bottom \(y (\d+)\)", p)
            if m:
                fr["tall"] = dict(gesture=int(m.group(1)), pinned=int(m.group(2)))
        fr.setdefault("fab", None)
        fr.setdefault("tall", None)
        # app bar details
        bt = fr["bar_text"]
        d = dict(kind="none", lead=None, title="", sub="", actions=[], text_action=None)
        if not bt.lower().startswith("none"):
            if "C-02" in bt:
                d["kind"] = "medium"
                m = re.search(r'title "([^"]+)"', bt)
                d["title"] = m.group(1) if m else ""
                if not m and "as S06" in bt:
                    d["title"] = "Good morning, Alex"
            else:
                d["kind"] = "c01"
                segs = bt.split(" · ")
                s1 = segs[1] if len(segs) > 1 else ""
                if "`close`" in s1 or "`close`" in bt.split(" · ")[1:2].__str__():
                    d["lead"] = "close"
                elif "(no back)" in bt or s1.startswith("title") or (s1.startswith('"') and "←" not in bt):
                    d["lead"] = None
                else:
                    d["lead"] = "back"
                if "←" in s1 and "(no back)" not in bt:
                    d["lead"] = "back"
                m = re.search(r'"([^"]+)"', s1)
                d["title"] = m.group(1) if m else ""
                m = re.search(r'subtitle "([^"]+)"', s1)
                d["sub"] = m.group(1) if m else ""
                m = re.search(r'text button "([^"]+)"', bt)
                d["text_action"] = m.group(1) if m else None
                acts = []
                for sg in segs[2:]:
                    mm = re.match(r"`(\w+)`(?: icon at)?(?: \((\d+), 44\))?", sg.strip())
                    if mm and mm.group(1) != "close":
                        acts.append([mm.group(1), int(mm.group(2)) if mm.group(2) else None])
                if fr["key"] in ("S11",):
                    acts = [["share", 320]]
                if fr["key"] == "S12" or fr["key"] == "S16":
                    acts = []
                for k, a_ in enumerate(acts):
                    if a_[1] is None:
                        a_[1] = 320 if k == len(acts) - 1 else 272
                d["actions"] = [(a_[0], a_[1]) for a_ in acts]
        fr["bar"] = d
    return frames


if __name__ == "__main__":
    fs = parse()
    print(len(fs), sum(len(f["rows"]) for f in fs))
    for f in fs:
        print(f["key"], f["x"], f["y"], f["w"], f["h"], f["bar"], f["nav"], f["fab"], f["tall"], len(f["rows"]))
