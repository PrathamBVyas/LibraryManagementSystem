import java.util.Comparator;

public final class LibraryComparators {
    public static final Comparator<LibraryItem> ITEM_BY_TITLE =
            Comparator.comparing(LibraryItem::getTitle);

    public static final Comparator<LibraryItem> ITEM_BY_ID =
            Comparator.comparing(LibraryItem::getId);

    public static final Comparator<Loan> LOAN_BY_DUE_THEN_ITEM_ID =
            Comparator.comparingInt(Loan::getDueDay)
                    .thenComparing(l -> l.getItem().getId());

    private LibraryComparators() {
    }

    public static Comparator<Loan> overdueOrder(int today) {
        return Comparator.comparingInt((Loan l) -> l.daysLate(today)).reversed()
                .thenComparing(l -> l.getItem().getId());
    }
}
