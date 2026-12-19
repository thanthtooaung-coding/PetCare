import re, collections
t = open(r'D:\GitHub\PetCare\PetCare-Design\06-Drawing-Preparation\walkthrough-10-low-fidelity-wireframes.md', encoding='utf8').read()
rows = [l for l in t.splitlines() if re.match(r'^\|\s*\d+[a-z]?\s*\|', l)]
print(len(rows))
c = collections.Counter()
for l in rows:
    cells = [x.strip() for x in l.strip().strip('|').split('|')]
    if len(cells) >= 7:
        c[cells[5][:90]] += 1
for k, v in c.most_common(300):
    print(v, k)
