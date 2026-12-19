import re, sys
fn = sys.argv[1]
t = open(r'D:\GitHub\PetCare\PetCare-Design\06-Drawing-Preparation\\' + fn, encoding='utf8').read().splitlines()
for i, l in enumerate(t):
    if l.startswith('#### ') or l.startswith('### ') or l.startswith('Frame at') or l.startswith('**App bar') or l.startswith('*States'):
        print(l[:600])
