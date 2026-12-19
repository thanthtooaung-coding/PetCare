# 🐾 PetCare – Android Pet Care Management Application

A native Android application concept designed to help pet owners manage their pets' daily care, feeding schedules, medical records, grooming routines, and personalized care checklists.

PetCare aims to make everyday pet care easier through organized task management, reminders, SMS-based task delegation, and intuitive gesture controls.

---

## 📌 Project Overview

**Project Name:** PetCare  
**Application Type:** Native Android Mobile Application  
**Platform:** Android  
**Programming Language:** Java  
**UI/UX Design Standard:** Google Material Design 3  
**Target Devices:** Android Smartphones and Tablets  
**Database:** Firebase / Local Data Storage  
**Project Status:** Design & Planning

### Project Objectives

- Help pet owners organize and manage multiple pets.
- Maintain pet profiles and important information.
- Manage feeding schedules and grooming routines.
- Maintain medical records and vaccination history.
- Generate personalized daily and weekly care checklists.
- Delegate pet care responsibilities through SMS.
- Provide notifications and reminders.
- Improve task management through gesture-based interactions.

---

## ✨ Core Features

### 1. 🐶 Pet Management

Manage multiple pets from one application.

- Add, view, edit, and delete pet profiles.
- Upload pet photographs.
- Store pet names, breeds, birth dates, ages, and genders.
- Record dietary preferences and allergies.
- Save favourite toys and additional notes.

### 2. 🍖 Feeding Schedule

Organize and monitor pet feeding activities.

- Create feeding schedules.
- Set feeding times and frequencies.
- Specify food names and quantities.
- Receive feeding reminders.
- Track completed feeding tasks.

### 3. 🏥 Medical Records

Keep important pet health information organized.

- Record medical history.
- Track vaccination information.
- Store medication names and dosages.
- Schedule medication reminders.
- Record veterinary visits and medical notes.

### 4. ✂️ Grooming Management

Maintain regular grooming routines.

- Create grooming schedules.
- Manage bathing activities.
- Track hair brushing and nail trimming.
- Set grooming reminders.
- Monitor completed grooming tasks.

### 5. ✅ Personalized Pet Care Checklist

Generate personalized care checklists for individual pets.

- Create daily and weekly routines.
- Select specific pets.
- Add customized care tasks.
- Set task dates and times.
- Add notes and required supplies.
- Track pending and completed tasks.
- Monitor overall checklist progress.

### 6. 📩 Task Delegation Through SMS

Allow pet owners to share care responsibilities.

- Select a pet and its checklist.
- Choose tasks to delegate.
- Select a recipient or enter a phone number.
- Generate personalized SMS messages.
- Preview and edit messages.
- Open the Android SMS application to send the message.

### 7. 🔔 Notifications & Reminders

Help pet owners remember important activities.

- Feeding reminders.
- Medication reminders.
- Grooming reminders.
- Vaccination reminders.
- Veterinary appointment reminders.
- Daily and weekly task reminders.

---

## 🚀 Desirable Feature – Gesture Controls

PetCare includes gesture-based interactions to make checklist management faster and more intuitive.

| Gesture | Action | Description |
|---|---|---|
| Swipe Left | Delete Task | Display a confirmation dialog before deleting a task. |
| Swipe Right | Complete Task | Mark a pending task as completed. |
| Shake Device | Reset Checklist | Reset today's task completion statuses after confirmation. |

### Gesture Interaction Workflow

**Swipe Left – Delete Task**

Detect Gesture → Identify Action → Check Threshold → Confirm Deletion → Update Checklist

**Swipe Right – Complete Task**

Detect Gesture → Identify Action → Check Threshold → Update Task Status → Update Progress

**Shake Device – Reset Today's Checklist**

Detect Shake → Identify Action → Confirm Reset → Reset Today's Completion Status → Recalculate Progress

Important: Resetting today's checklist must not delete task definitions, care routines, historical completion records, or medical records.

---

## 🛠️ Technology Stack

| Category | Technology |
|---|---|
| Platform | Android |
| Programming Language | Java |
| IDE | Android Studio |
| UI Design | Material Design 3 |
| Database / Storage | Firebase / Local Storage |
| Gesture Detection | Android Gesture Detection & Accelerometer |
| Notifications | Android Notification System |
| SMS Delegation | Android SMS Intent |
| Diagrams & Wireframes | Draw.io |

---

## 🎨 UI/UX Design

PetCare follows Google Material Design 3 principles to provide a consistent, accessible, and user-friendly experience.

### Design Principles

- Clean and intuitive navigation.
- Consistent spacing and typography.
- Reusable UI components.
- Responsive layouts for smartphones and tablets.
- Clear visual feedback.
- Accessible interaction elements.
- Consistent Material Design components.

---

## 📐 Project Documentation

The `PetCare-Design/` directory contains the project's design and planning documentation.

| Directory | Description |
|---|---|
| `01-Project-Overview/` | Project introduction, objectives, and feature inventory. |
| `02-Flowcharts/` | Application processes and functional flowcharts. |
| `03-Wireframes/` | Screen hierarchy, screen inventory, and wireframe specifications. |
| `04-Design-System/` | Colours, typography, spacing, components, and design principles. |
| `05-Validation/` | Requirements mapping and design review documentation. |
| `06-Drawing-Preparation/` | Draw.io setup, drawing walkthroughs, and diagram preparation. |

The documentation covers application navigation, authentication, pet management, feeding, medical records, grooming, care checklists, SMS delegation, and gesture controls.

---

## 📱 Target Devices

PetCare is designed for two Android device categories.

**Smartphones**
- Mobile-first layouts.
- Bottom navigation.
- Touch-friendly controls.
- Compact cards and lists.

**Tablets**
- Responsive layouts.
- Navigation rail.
- Two-pane views.
- Improved use of available screen space.

---

## 🗺️ Development Roadmap

- [x] Project concept and requirements analysis.
- [x] Core feature identification.
- [x] Screen hierarchy planning.
- [x] Flowchart specifications.
- [x] Wireframe specifications.
- [x] Material Design 3 design system planning.
- [x] Gesture interaction planning.
- [x] Complete Draw.io diagrams and wireframes.
- [ ] Android Studio project initialization.
- [ ] Authentication implementation.
- [ ] Pet management implementation.
- [ ] Feeding and grooming implementation.
- [ ] Medical records implementation.
- [ ] Personalized checklist implementation.
- [ ] SMS task delegation implementation.
- [ ] Gesture controls implementation.
- [ ] Notifications and reminders implementation.
- [ ] Application testing and evaluation.

---

## 📂 Repository Structure

```text
PetCare/
│
├── README.md
│
└── PetCare-Design/
    │
    ├── 01-Project-Overview/
    │
    ├── 02-Flowcharts/
    │
    ├── 03-Wireframes/
    │
    ├── 04-Design-System/
    │
    ├── 05-Validation/
    │
    └── 06-Drawing-Preparation/
```

---

## 🎯 Project Vision

PetCare aims to provide a simple and reliable way for pet owners to organize their pets' everyday needs.

From feeding and grooming to medical records and shared responsibilities, the application brings essential pet care activities together in one convenient mobile platform.

**One App. Every Pet. Better Care.**

---

## 👨‍💻 Author

**Thant Htoo Aung**

GitHub: [@thanthtooaung-coding](https://github.com/thanthtooaung-coding)

Project Repository: [PetCare](https://github.com/thanthtooaung-coding/PetCare)

---

*PetCare – Native Android Pet Care Management Application.*

---

## Implementation status

The Android app (Java + XML, Material 3, Firebase Auth + Cloud Firestore, local pet photos) is implemented in `app/`.
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/FIREBASE.md](docs/FIREBASE.md), [docs/BUILD_AND_BLUESTACKS.md](docs/BUILD_AND_BLUESTACKS.md), [docs/TESTING.md](docs/TESTING.md), [docs/TEST_EXECUTION_REPORT.md](docs/TEST_EXECUTION_REPORT.md) and [docs/KNOWN_ISSUES_AND_TROUBLESHOOTING.md](docs/KNOWN_ISSUES_AND_TROUBLESHOOTING.md). Screenshots are in `docs/screenshots/`.
