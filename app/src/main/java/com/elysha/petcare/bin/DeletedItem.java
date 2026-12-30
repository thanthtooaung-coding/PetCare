package com.elysha.petcare.bin;

import com.elysha.petcare.R;
import com.elysha.petcare.data.firebase.FirestoreRefs;

import java.util.Date;

/** One record in the Recycle Bin: enough to show it, restore it or delete it for good. */
public final class DeletedItem {
    public enum Type {
        PET(FirestoreRefs.PETS, "name", R.string.bin_type_pet, R.drawable.ic_pets),
        TASK(FirestoreRefs.TASKS, "title", R.string.bin_type_task, R.drawable.ic_tasks),
        ROUTINE(FirestoreRefs.ROUTINES, "title", R.string.bin_type_routine, R.drawable.ic_routines),
        EXPENSE(FirestoreRefs.EXPENSES, "title", R.string.bin_type_expense, R.drawable.ic_wallet),
        PLACE(FirestoreRefs.PLACES, "name", R.string.bin_type_place, R.drawable.ic_place);

        public final String collection;
        /** The document field that holds the record's name. */
        public final String nameField;
        public final int label;
        public final int icon;

        Type(String collection, String nameField, int label, int icon) {
            this.collection = collection;
            this.nameField = nameField;
            this.label = label;
            this.icon = icon;
        }
    }

    public final Type type;
    public final String id;
    public final String name;
    /** The pet a task or routine belongs to; null for the other types. */
    public final String petName;
    public final Date deletedAt;
    public final Date expireAt;

    public DeletedItem(Type type, String id, String name) {
        this(type, id, name, null, null, null);
    }

    public DeletedItem(Type type, String id, String name, String petName, Date deletedAt, Date expireAt) {
        this.type = type;
        this.id = id;
        this.name = name == null ? "" : name;
        this.petName = petName;
        this.deletedAt = deletedAt;
        this.expireAt = expireAt;
    }

    public String key() { return type.name() + "/" + id; }
}
