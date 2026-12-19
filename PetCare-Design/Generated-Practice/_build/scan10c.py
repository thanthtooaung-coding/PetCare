import re, sys
t = open(r'D:\GitHub\PetCare\PetCare-Design\06-Drawing-Preparation\walkthrough-10-low-fidelity-wireframes.md', encoding='utf8').read().splitlines()
cur = None
for l in t:
    if l.startswith('#### '):
        cur = l[5:12]
        print('==', l[5:60])
    m = re.match(r'^\|\s*(\d+[a-z]?)\s*\|(.*)$', l)
    if m and cur:
        cells = [x.strip() for x in l.strip().strip('|').split('|')]
        if len(cells) >= 7:
            print(f"{cells[0]:>3} {cells[1][:120]} @{cells[2]},{cells[3]} {cells[4]} -> {cells[6][:40]}")
