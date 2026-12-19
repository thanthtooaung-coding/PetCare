"""Validate each page of the final file separately with the skill's validate.py (ids are page-scoped in Draw.io)."""
import re, os, subprocess, collections, sys

HERE = os.path.dirname(os.path.abspath(__file__))
FILE = os.path.join(os.path.dirname(HERE), "PetCare-Practice.drawio")
V = r"C:\Users\thant\.claude\skills\drawio-skill\scripts\validate.py"
s = open(FILE, encoding="utf8").read()
head = s[: s.index("<diagram")]
pages = re.findall(r"<diagram .*?</diagram>", s, re.S)
os.makedirs(os.path.join(HERE, "tmp", "pp"), exist_ok=True)
tot = collections.Counter()
for k, p in enumerate(pages):
    fn = os.path.join(HERE, "tmp", "pp", f"p{k:02d}.drawio")
    open(fn, "w", encoding="utf8").write(head + p + "\n</mxfile>")
    r = subprocess.run([sys.executable, V, "--score", fn], capture_output=True, text=True)
    lines = r.stdout.splitlines()
    cnt = collections.Counter(re.match(r"\w+: \[([A-Z0-9-]+)\]", l).group(1) for l in lines if re.match(r"\w+: \[", l))
    tot.update(cnt)
    nm = re.search(r'name="([^"]+)"', p).group(1)
    print(f"{k:02d} {nm:42s} {dict(cnt)} | {lines[-1] if lines else ''}")
    open(os.path.join(HERE, "tmp", "pp", f"p{k:02d}.txt"), "w", encoding="utf8").write(r.stdout)
print("TOTAL", dict(tot))
