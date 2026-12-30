// Run with: npm test   (starts the Firestore emulator, runs these, stops it)
const { test, before, after, beforeEach } = require('node:test');
const assert = require('node:assert');
const fs = require('node:fs');
const path = require('node:path');
const { initializeTestEnvironment, assertFails, assertSucceeds } = require('@firebase/rules-unit-testing');
const { doc, getDoc, setDoc, deleteDoc, collection, getDocs, writeBatch, serverTimestamp, deleteField, updateDoc, query, where } = require('firebase/firestore');

let env;

before(async () => {
  const [host, port] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8080').split(':');
  env = await initializeTestEnvironment({
    projectId: 'demo-rulestest',
    firestore: { host, port: Number(port), rules: fs.readFileSync(path.join(__dirname, '..', 'firestore.rules'), 'utf8') },
  });
});
after(async () => { await env.cleanup(); });
beforeEach(async () => { await env.clearFirestore(); });

const alice = () => env.authenticatedContext('alice').firestore();
const bob = () => env.authenticatedContext('bob').firestore();
const anon = () => env.unauthenticatedContext().firestore();

const pet = { name: 'Milo', species: 'Cat', photoUrl: 'https://res.cloudinary.com/demo/image/upload/v1/petcare/alice/p1.jpg' };
const task = { title: 'Feed Milo', completed: false };
const place = { placeId: 'x1', ownerUid: 'alice', name: 'Happy Paws Vet', category: 'VETERINARY', address: '1 Main St', latitude: 16.84, longitude: 96.17, phone: '+95 9 123 456', notes: null, associatedPetIds: ['p1'], isFavorite: false, createdAt: new Date(), updatedAt: new Date() };
const routine = { title: 'Morning walk', frequency: 'DAILY' };

const expense = { ownerUid: 'alice', title: 'Vet visit', amountMinor: 4500, currency: 'USD', category: 'VETERINARY', date: new Date(), petIds: ['p1'], petNames: ['Milo'], notes: null, nextDate: null };

test('anonymous users are denied everywhere', async () => {
  await assertFails(getDoc(doc(anon(), 'users/alice')));
  await assertFails(setDoc(doc(anon(), 'users/alice/pets/p1'), pet));
  await assertFails(getDocs(collection(anon(), 'users/alice/pets')));
});

test('owner can create, read, update and delete their own pet', async () => {
  const ref = doc(alice(), 'users/alice/pets/p1');
  await assertSucceeds(setDoc(ref, pet));
  await assertSucceeds(getDoc(ref));
  await assertSucceeds(setDoc(ref, { ...pet, name: 'Milo II' }));
  await assertSucceeds(deleteDoc(ref));
});

test("a user cannot read or write another user's data", async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'users/alice/pets/p1'), pet);
  });
  await assertFails(getDoc(doc(bob(), 'users/alice/pets/p1')));
  await assertFails(getDocs(collection(bob(), 'users/alice/pets')));
  await assertFails(setDoc(doc(bob(), 'users/alice/pets/p2'), pet));
  await assertFails(deleteDoc(doc(bob(), 'users/alice/pets/p1')));
  await assertFails(getDoc(doc(bob(), 'users/alice')));
});

test('profile may not contain a password field', async () => {
  const ref = doc(alice(), 'users/alice');
  await assertSucceeds(setDoc(ref, { name: 'Alice', email: 'a@example.com' }));
  await assertFails(setDoc(ref, { name: 'Alice', email: 'a@example.com', password: 'hunter22' }));
});

test('pet photo must be an https Cloudinary URL', async () => {
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { ...pet, photoUrl: 'http://res.cloudinary.com/x.jpg' }));
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { ...pet, photoUrl: 'https://evil.example.com/x.jpg' }));
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { ...pet, photoUrl: 'https://res.cloudinary.com/../x' }));
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/pets/p1'), pet));
});

test('pet validation: name required and photo path must not traverse directories', async () => {
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { name: '', species: 'Cat' }));
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { species: 'Cat' }));
  await assertFails(setDoc(doc(alice(), 'users/alice/pets/p1'), { ...pet, photoUrl: '../../secret' }));
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/pets/p1'), { name: 'Rex', photoUrl: null }));
});

test('task validation: title and boolean completed flag', async () => {
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/careTasks/t1'), task));
  await assertFails(setDoc(doc(alice(), 'users/alice/careTasks/t2'), { title: '', completed: false }));
  await assertFails(setDoc(doc(alice(), 'users/alice/careTasks/t3'), { title: 'x', completed: 'yes' }));
});

test('routine frequency must be DAILY or WEEKLY', async () => {
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/careRoutines/r1'), routine));
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/careRoutines/r2'), { ...routine, frequency: 'WEEKLY' }));
  await assertFails(setDoc(doc(alice(), 'users/alice/careRoutines/r3'), { ...routine, frequency: 'HOURLY' }));
});

test('routine supplies, notes and image are optional and checked', async () => {
  const ref = doc(alice(), 'users/alice/careRoutines/r4');
  await assertSucceeds(setDoc(ref, { ...routine, supplies: null, description: null, imageUrl: null }));
  await assertSucceeds(setDoc(ref, { ...routine, supplies: 'Lead, bags', description: 'Use the park gate',
    imageUrl: 'https://res.cloudinary.com/demo/image/upload/v1/petcare/alice/routine_r4.jpg' }));
  await assertFails(setDoc(ref, { ...routine, supplies: 'x'.repeat(301) }));
  await assertFails(setDoc(ref, { ...routine, description: 'x'.repeat(1001) }));
  await assertFails(setDoc(ref, { ...routine, imageUrl: 'http://evil.example/x.jpg' }));
  await assertFails(setDoc(ref, { ...routine, imageUrl: 42 }));
});

test('completions and reminders are owner-only', async () => {
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/taskCompletions/t1'), { title: 'Feed Milo' }));
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/reminders/t1'), { title: 'Feed Milo' }));
  await assertFails(getDoc(doc(bob(), 'users/alice/taskCompletions/t1')));
  await assertFails(setDoc(doc(bob(), 'users/alice/reminders/t9'), { title: 'x' }));
});

test('unknown top-level collections are denied (no catch-all rule)', async () => {
  await assertFails(setDoc(doc(alice(), 'publicStuff/x'), { a: 1 }));
  await assertFails(getDoc(doc(alice(), 'publicStuff/x')));
  await assertFails(setDoc(doc(alice(), 'users/alice/secrets/s1'), { a: 1 }));
});

test('completing a task: the same batch the app sends (update + completion + reminder delete) is allowed', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'users/alice/careTasks/t1'), { title: 'Feed Milo', completed: false, petId: 'p1' });
  });
  const db = alice();
  const batch = writeBatch(db);
  batch.update(doc(db, 'users/alice/careTasks/t1'), { completed: true, completedAt: serverTimestamp(), updatedAt: serverTimestamp() });
  batch.set(doc(db, 'users/alice/taskCompletions/t1'), { ownerUid: 'alice', taskId: 't1', title: 'Feed Milo' });
  batch.delete(doc(db, 'users/alice/reminders/t1'));
  await assertSucceeds(batch.commit());
});

test('un-completing a task: completedAt removed and completion record deleted', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'users/alice/careTasks/t1'), { title: 'Feed Milo', completed: true, completedAt: new Date() });
    await setDoc(doc(ctx.firestore(), 'users/alice/taskCompletions/t1'), { title: 'Feed Milo' });
  });
  const db = alice();
  const batch = writeBatch(db);
  batch.update(doc(db, 'users/alice/careTasks/t1'), { completed: false, completedAt: deleteField(), updatedAt: serverTimestamp() });
  batch.delete(doc(db, 'users/alice/taskCompletions/t1'));
  await assertSucceeds(batch.commit());
});

// ---- Isolation between users, for every collection the app uses ------------------------------------------------
const COLLECTIONS = {
  pets: pet,
  careTasks: task,
  careRoutines: routine,
  taskCompletions: { taskId: 't1', completedAt: new Date() },
  reminders: { taskId: 't1', title: 'Feed Milo' },
  places: place,
  expenses: expense,
};

for (const [name, data] of Object.entries(COLLECTIONS)) {
  test(`${name}: another signed-in user can neither read, list, create, update nor delete`, async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), `users/alice/${name}/x1`), data);
    });
    await assertFails(getDoc(doc(bob(), `users/alice/${name}/x1`)));
    await assertFails(getDocs(collection(bob(), `users/alice/${name}`)));
    await assertFails(setDoc(doc(bob(), `users/alice/${name}/x2`), data));
    await assertFails(updateDoc(doc(bob(), `users/alice/${name}/x1`), { title: 'hacked' }));
    await assertFails(deleteDoc(doc(bob(), `users/alice/${name}/x1`)));
    // and the owner still can read what is theirs
    await assertSucceeds(getDoc(doc(alice(), `users/alice/${name}/x1`)));
  });

  test(`${name}: signed-out users are denied`, async () => {
    await assertFails(getDocs(collection(anon(), `users/alice/${name}`)));
    await assertFails(setDoc(doc(anon(), `users/alice/${name}/x1`), data));
  });
}

// ---- Places ----------------------------------------------------------------------------------------------------
test('places: owner can create, read, update (favourite) and delete', async () => {
  const ref = doc(alice(), 'users/alice/places/pl1');
  await assertSucceeds(setDoc(ref, place));
  await assertSucceeds(getDoc(ref));
  await assertSucceeds(setDoc(ref, { ...place, isFavorite: true, updatedAt: serverTimestamp() }));
  await assertSucceeds(deleteDoc(ref));
});

test('places: optional text fields may be null or absent', async () => {
  const { address, phone, notes, ...bare } = place;
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/places/pl2'), bare));
  await assertSucceeds(setDoc(doc(alice(), 'users/alice/places/pl3'), { ...place, address: null, phone: null, notes: null }));
});

test('places: coordinates must be real latitude/longitude numbers', async () => {
  const ref = doc(alice(), 'users/alice/places/pl4');
  await assertFails(setDoc(ref, { ...place, latitude: 91 }));
  await assertFails(setDoc(ref, { ...place, latitude: -90.5 }));
  await assertFails(setDoc(ref, { ...place, longitude: 181 }));
  await assertFails(setDoc(ref, { ...place, longitude: -180.01 }));
  await assertFails(setDoc(ref, { ...place, latitude: '16.84' }));
  await assertFails(setDoc(ref, { ...place, longitude: null }));
  const { latitude, ...noLat } = place;
  await assertFails(setDoc(ref, noLat));
  await assertSucceeds(setDoc(ref, { ...place, latitude: 90, longitude: -180 }));
});

test('places: name, category, favourite flag and pet list are validated', async () => {
  const ref = doc(alice(), 'users/alice/places/pl5');
  await assertFails(setDoc(ref, { ...place, name: '' }));
  await assertFails(setDoc(ref, { ...place, name: 'x'.repeat(81) }));
  await assertFails(setDoc(ref, { ...place, category: 'CASINO' }));
  await assertFails(setDoc(ref, { ...place, category: null }));
  await assertFails(setDoc(ref, { ...place, isFavorite: 'yes' }));
  await assertFails(setDoc(ref, { ...place, associatedPetIds: 'p1' }));
  await assertFails(setDoc(ref, { ...place, associatedPetIds: Array.from({ length: 21 }, (_, i) => 'p' + i) }));
  await assertFails(setDoc(ref, { ...place, notes: 'n'.repeat(1001) }));
  await assertFails(setDoc(ref, { ...place, address: 'a'.repeat(301) }));
  await assertFails(setDoc(ref, { ...place, phone: 'p'.repeat(31) }));
});

test('careTasks: optional placeId must be a short string or null', async () => {
  const ref = doc(alice(), 'users/alice/careTasks/t9');
  await assertSucceeds(setDoc(ref, { ...task, placeId: 'pl1' }));
  await assertSucceeds(setDoc(ref, { ...task, placeId: null }));
  await assertSucceeds(setDoc(ref, task));
  await assertFails(setDoc(ref, { ...task, placeId: 42 }));
  await assertFails(setDoc(ref, { ...task, placeId: 'x'.repeat(101) }));
});

test('places: nothing is readable or writable outside the owner path', async () => {
  await assertFails(setDoc(doc(alice(), 'places/pl1'), place));
  await assertFails(setDoc(doc(alice(), 'users/bob/places/pl1'), place));
});

// ---- Recycle Bin -----------------------------------------------------------------------------------------------
const DAY = 24 * 3600 * 1000;
const deletedNow = () => { const d = new Date(); return { deletedAt: d, expireAt: new Date(d.getTime() + 30 * DAY) }; };

for (const [name, data] of Object.entries({ pets: pet, careTasks: task, careRoutines: routine, places: place, expenses: expense, taskCompletions: COLLECTIONS.taskCompletions })) {
  test(`${name}: a record can be moved to the bin for exactly 30 days, restored and deleted`, async () => {
    const ref = doc(alice(), `users/alice/${name}/b1`);
    await assertSucceeds(setDoc(ref, data));
    const now = new Date();
    await assertFails(updateDoc(ref, { deletedAt: now, expireAt: new Date(now.getTime() + 29 * DAY) }));
    await assertFails(updateDoc(ref, { deletedAt: now }));
    await assertFails(updateDoc(ref, { expireAt: now }));
    await assertFails(updateDoc(ref, { deletedAt: 'yesterday', expireAt: 'today' }));
    await assertSucceeds(updateDoc(ref, deletedNow()));
    await assertSucceeds(updateDoc(ref, { deletedAt: deleteField(), expireAt: deleteField() }));
    await assertSucceeds(deleteDoc(ref));
  });
}

test('bin: another user can neither delete into it, restore from it nor query it', async () => {
  await env.withSecurityRulesDisabled(async (ctx) => {
    await setDoc(doc(ctx.firestore(), 'users/alice/pets/b2'), { ...pet, ...deletedNow() });
  });
  await assertFails(updateDoc(doc(bob(), 'users/alice/pets/b2'), { deletedAt: deleteField(), expireAt: deleteField() }));
  await assertFails(getDocs(query(collection(bob(), 'users/alice/pets'), where('deletedAt', '>', new Date(0)))));
  await assertSucceeds(getDocs(query(collection(alice(), 'users/alice/pets'), where('deletedAt', '>', new Date(0)))));
});

// ---- Expenses --------------------------------------------------------------------------------------------------
test('expenses: owner can create, change and delete, also shared between pets', async () => {
  const ref = doc(alice(), 'users/alice/expenses/e1');
  await assertSucceeds(setDoc(ref, expense));
  await assertSucceeds(setDoc(ref, { ...expense, petIds: ['p1', 'p2'], petNames: ['Milo', 'Biscuit'], amountMinor: 5000 }));
  await assertSucceeds(deleteDoc(ref));
});

test('expenses: invalid values are refused', async () => {
  const bad = [{ amountMinor: 0 }, { amountMinor: -5 }, { amountMinor: 12.5 }, { amountMinor: '45' }, { currency: 'usd' }, { currency: null },
    { category: 'CARS' }, { date: 'today' }, { petIds: [], petNames: [] }, { petNames: [] }, { title: '' }, { ownerUid: 'bob' },
    { notes: 'x'.repeat(1001) }, { nextDate: 'soon' }];
  for (const b of bad) await assertFails(setDoc(doc(alice(), 'users/alice/expenses/e2'), { ...expense, ...b }));
});

// ---- Pet health ------------------------------------------------------------------------------------------------
test('pets: health lists are optional and limited to 50 entries', async () => {
  const ref = doc(alice(), 'users/alice/pets/h1');
  await assertSucceeds(setDoc(ref, pet));
  await assertSucceeds(setDoc(ref, { ...pet, allergies: [{ name: 'Chicken', type: 'FOOD', severity: 'MILD' }], vaccinations: [], favouriteToys: [{ name: 'Ball' }] }));
  await assertFails(setDoc(ref, { ...pet, allergies: Array(51).fill({ name: 'x' }) }));
  await assertFails(setDoc(ref, { ...pet, vaccinations: 'rabies' }));
});
