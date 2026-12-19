# Draw.io Setup Guide (Phase 2)

## 1. What I verified on this computer

| Item | Status | How checked |
|---|---|---|
| Draw.io Desktop app / CLI | **Installed, v32.8.8** at `%LOCALAPPDATA%\Programs\draw.io\draw.io.exe` (user install, not on PATH) | `--version` printed 32.8.8. A one-shape test file in a temporary folder exported to PNG correctly (`-x -f png -p 1`) |
| Draw.io Skill (`agents365-ai/drawio-skill`) | **Installed, v3.5.1** in `~\.claude\skills\drawio-skill` (commit `bb6b351`, cloned from GitHub) | `SKILL.md` read. `validate.py` ran on the test file (0 errors, 0 warnings). `diagramctl.py doctor` found Python 3.14, draw.io, git and PIL |
| Graphviz | Not installed | Only needed for the skill's auto-layout, which this project doesn't use |

**Note on page numbers:** in Draw.io 30+ the CLI page index starts at **1** (`-p 1` = page `00 - Design System`, `-p 10` = page `09 - Gesture Controls Flow`).

### How the skill is used in this project
- The skill has `disable-model-invocation: true`. Claude won't trigger it on its own. You can call it by typing `/drawio-skill` (it appears after a new session starts).
- **Used for reviewing your work only:**
  - `validate.py` finds dangling connectors, duplicate IDs, broken parents, overlapping shapes and lines routed through shapes.
  - The Draw.io CLI renders a page to a temporary PNG for visual inspection.
  - `drawiodiff.py` compares two versions of your file.
- **Not used:** its generation features (Mermaid → drawio, auto-layout, XML authoring). They would produce the diagrams for you, which the assignment forbids.

## 2. Install Draw.io Desktop (needed for drawing, and for my visual reviews)

Pick **one**:

```powershell
winget install JGraph.Draw
```

Or download the Windows installer from the official releases page: `https://github.com/jgraph/drawio-desktop/releases` (the `.exe` file whose name ends in `-windows-installer.exe`).

Check it (the skill's README recommends **version 30 or newer**):

```powershell
& "C:\Program Files\draw.io\draw.io.exe" --version
```

(If it installed for your user only, the path is `$env:LOCALAPPDATA\Programs\draw.io\draw.io.exe`.)

> You can also draw in the browser at `app.diagrams.net`. Choose *Device* as the storage location so the file stays on your computer. The Desktop app is still needed so I can render your pages to PNG during reviews.

## 3. Install the Draw.io Skill (optional but requested)

According to its README, the skill is the `skills/drawio-skill/` subfolder of the repository. `SKILL.md` must end up directly at `<skills folder>\drawio-skill\SKILL.md`. Don't clone the whole repository into the skills folder.

**Option A — installer (README's "any agent" method):**
```powershell
npx skills add Agents365-ai/drawio-skill -g
```

**Option B — manual copy (Windows version of the README's manual steps):**
```powershell
git clone https://github.com/Agents365-ai/drawio-skill.git "$HOME\src\drawio-skill"
```
```powershell
New-Item -ItemType Directory -Force "$HOME\.claude\skills" | Out-Null; Copy-Item -Recurse "$HOME\src\drawio-skill\skills\drawio-skill" "$HOME\.claude\skills\drawio-skill"
```

The README says the destination folder must not exist yet. Start a new Claude session afterwards so the skill is loaded.

### What the skill can do for this project (per its README, to be confirmed after install)
| Capability | Use in PetCare |
|---|---|
| `validate.py` (score / strict) | Structural check of **your** pages: overlaps, unconnected edges |
| Export to PNG via the Desktop CLI | Lets me *look* at your page during a review |
| `drawiodiff.py` | Compare two saved versions of your file to see what you changed after feedback |
| Diagram **generation** | **Not used.** Your assignment forbids AI-generated diagrams, so I won't ask the skill to generate any page |

## 4. Draw.io settings to use for every page

1. **Units:** *File → Properties* (or *Extras → Units*) → **Pixels**. Treat 1 px = 1 dp.
2. **Grid:** right panel → *Diagram* tab → *Grid* on, size **8**. Keep *View → Grid* and *Snap to grid* on.
3. **Page view:** *View → Page View* on. Set the page size per page (see `page-organisation.md`) under *Diagram → Paper size → Custom*.
4. **Default font:** select any shape → *Text* tab → Font: **Roboto**. Then *Edit → Edit Style* and *Edit → Set as Default Style* so new shapes start in Roboto.
5. **Connector default:** draw one connector. Set *Style → Waypoints: Orthogonal*, *Rounded* on, line end *block arrow*, line 1.5 px, colour `#3F4948`. Then *Edit → Set as Default Style*.
6. **Shape libraries:** left panel → *+ More Shapes* → tick **General, Flowchart, Basic, Advanced, Android, Mockups** → *Apply*.
7. **Scratchpad:** left panel → *Scratchpad* (if hidden: *View → Scratchpad*). You'll store reusable components here.
8. **Layers:** *View → Layers* (Ctrl+Shift+L). On wireframe pages, create a layer named **Annotations** for callouts and a layer named **Guides** for margin lines, so you can hide them for a clean export.
9. **Save format:** *File → Properties → Compressed* **off**, so the XML stays readable for my reviews.

## 5. Shapes you'll use (where to find them)

| Need | Library → shape name |
|---|---|
| Start/End | Flowchart → *Terminator* |
| Process | Flowchart → *Process* |
| Decision | Flowchart → *Decision* |
| Input/Output | Flowchart → *Data* |
| Calls another flowchart | Flowchart → *Predefined Process* |
| Jump point | Flowchart → *On-page Reference* (small circle) |
| Note / rule box | General → *Note* (folded corner) or Basic → *Callout* |
| Swimlane | General/Advanced → *Swimlane*, or *Container → Vertical/Horizontal Pool* |
| Phone frame | Basic *Rounded rectangle* 360 × 800 (simplest), or Android → *Phone* |
| Icons | Type the Material Symbol name in a 24 × 24 box, or search the shape panel (e.g. "delete", "check") |
| Image placeholder | Mockups → *Image placeholder*, or a rectangle with two diagonal lines |
| Toggle/switch, checkbox, slider | Mockups → *Forms* |
