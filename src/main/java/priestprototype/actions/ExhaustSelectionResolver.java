package priestprototype.actions;

import java.util.List;

/** Resolves the selection-screen result without consulting the hand, which no longer contains selected cards. */
final class ExhaustSelectionResolver {
    interface Operation<T> {
        void apply(T item);
    }

    private ExhaustSelectionResolver() { }

    static <T> int exhaustSelected(List<T> selectedItems, Operation<T> operation) {
        if (selectedItems == null || operation == null) return 0;
        int exhausted = 0;
        for (T item : selectedItems) {
            if (item == null) continue;
            operation.apply(item);
            exhausted++;
        }
        return exhausted;
    }
}
