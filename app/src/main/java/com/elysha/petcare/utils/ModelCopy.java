package com.elysha.petcare.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Shallow field-by-field copy of a model object (lists are copied too).
 *
 * <p>Edit screens must change a copy, never the instance that the list adapter is showing. Otherwise the
 * adapter's current item already holds the new values when the Firestore snapshot arrives, DiffUtil sees "no
 * change" and the list row keeps showing the old text.
 */
public final class ModelCopy {
    private ModelCopy() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> T of(T source) {
        if (source == null) return null;
        try {
            T copy = (T) source.getClass().getDeclaredConstructor().newInstance();
            for (Field f : source.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(source);
                if (v instanceof List) v = new ArrayList((List) v);
                f.set(copy, v);
            }
            return copy;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot copy " + source.getClass().getSimpleName(), e);
        }
    }
}
