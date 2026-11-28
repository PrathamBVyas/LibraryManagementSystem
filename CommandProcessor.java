import java.util.ArrayList;
import java.util.List;

public class CommandProcessor {
    private Library library;

    public CommandProcessor(Library library) {
        this.library = library;
    }

    public void execute(String line) throws LibraryException {
        String[] p = line.split("\\|");
        switch (p[0]) {
            case "ADD_BOOK":
                library.addItem(new Book(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_MAGAZINE":
                library.addItem(new Magazine(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_REFERENCE":
                library.addItem(new ReferenceBook(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_MEMBER":
                library.addMember(createMember(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "BORROW":
                System.out.println("OK due on day " + library.borrow(p[1], p[2]));
                break;
            case "RETURN": {
                ReturnResult r = library.returnItem(p[1]);
                if (r.wasReissued()) {
                    Loan l = r.getReissuedLoan();
                    System.out.println("OK fine " + r.getFine() + ", issued to "
                            + l.getMember().getId() + " due on day " + l.getDueDay());
                } else {
                    System.out.println("OK fine " + r.getFine());
                }
                break;
            }
            case "ADVANCE":
                library.advance(Integer.parseInt(p[1]));
                System.out.println("OK today is day " + library.getToday());
                break;
            case "RESERVE":
                library.reserve(p[1], p[2]);
                System.out.println("OK reserved");
                break;
            case "SEARCH": {
                List<String> rows = new ArrayList<>();
                for (LibraryItem item : library.search(p[1])) {
                    rows.add(item.getId() + "|" + item.getType() + "|" + item.getTitle());
                }
                printReport(rows);
                break;
            }
            case "LOANS": {
                List<String> rows = new ArrayList<>();
                for (Loan l : library.getLoansOf(p[1])) {
                    rows.add(l.getItem().getId() + "|" + l.getItem().getTitle() + "|" + l.getDueDay());
                }
                printReport(rows);
                break;
            }
            case "OVERDUE": {
                List<String> rows = new ArrayList<>();
                int today = library.getToday();
                for (Loan l : library.getOverdueLoans()) {
                    rows.add(l.getItem().getId() + "|" + l.getMember().getId() + "|"
                            + l.daysLate(today) + "|" + l.fine(today));
                }
                printReport(rows);
                break;
            }
            case "INVENTORY": {
                List<String> rows = new ArrayList<>();
                for (LibraryItem item : library.getAllItems()) {
                    rows.add(item.getId() + "|" + item.getType() + "|" + library.getStatus(item));
                }
                printReport(rows);
                break;
            }
            default:
                break;
        }
    }

    private Member createMember(String id, String name, String type) {
        switch (type) {
            case "STUDENT":
                return new Student(id, name);
            case "STAFF":
                return new Staff(id, name);
            default:
                return new Faculty(id, name);
        }
    }

    private void printReport(List<String> rows) {
        if (rows.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (String row : rows) {
            System.out.println(row);
        }
    }
}
