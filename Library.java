import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Library {
    private int today;
    private Map<String, LibraryItem> items;
    private Map<String, Member> members;
    private Map<String, Loan> loans;
    private Map<String, Queue<Member>> reservations;

    public Library() {
        today = 0;
        items = new HashMap<>();
        members = new HashMap<>();
        loans = new HashMap<>();
        reservations = new HashMap<>();
    }

    public void addItem(LibraryItem item) {
        items.put(item.getId(), item);
    }

    public void addMember(Member member) {
        members.put(member.getId(), member);
    }

    public int borrow(String memberId, String itemId) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        if (!(item instanceof Borrowable)) {
            throw ItemNotAvailableException.notBorrowable(itemId);
        }
        if (loans.containsKey(itemId)) {
            throw ItemNotAvailableException.onLoan(itemId);
        }
        if (countLoansOf(member) >= member.getMaxItems()) {
            throw new BorrowLimitExceededException(memberId, member.getMaxItems());
        }
        return issue(member, (Borrowable) item).getDueDay();
    }

    public ReturnResult returnItem(String itemId) throws LibraryException {
        findItem(itemId);
        Loan loan = loans.get(itemId);
        if (loan == null) {
            throw new ItemNotOnLoanException(itemId);
        }
        int fine = loan.fine(today);
        loans.remove(itemId);
        Loan reissued = null;
        Queue<Member> queue = reservations.get(itemId);
        if (queue != null) {
            Member next = pollNextEligible(queue);
            if (next != null) {
                reissued = issue(next, loan.getItem());
            }
        }
        return new ReturnResult(fine, reissued);
    }

    public void reserve(String memberId, String itemId) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        if (!(item instanceof Borrowable)) {
            throw ItemNotAvailableException.notBorrowable(itemId);
        }
        Loan loan = loans.get(itemId);
        if (loan == null) {
            throw ReservationNotAllowedException.available(itemId);
        }
        if (loan.getMember() == member) {
            throw ReservationNotAllowedException.alreadyHolds(memberId, itemId);
        }
        Queue<Member> queue = reservations.computeIfAbsent(itemId, k -> new LinkedList<>());
        if (queue.contains(member)) {
            throw ReservationNotAllowedException.alreadyReserved(memberId, itemId);
        }
        queue.add(member);
    }

    public void advance(int days) {
        today += days;
    }

    public int getToday() {
        return today;
    }

    public List<LibraryItem> search(String text) {
        String needle = text.toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase().contains(needle)) {
                result.add(item);
            }
        }
        result.sort(LibraryComparators.ITEM_BY_TITLE);
        return result;
    }

    public List<Loan> getLoansOf(String memberId) throws LibraryException {
        Member member = findMember(memberId);
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.values()) {
            if (loan.getMember() == member) {
                result.add(loan);
            }
        }
        result.sort(LibraryComparators.LOAN_BY_DUE_THEN_ITEM_ID);
        return result;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.values()) {
            if (loan.isOverdue(today)) {
                result.add(loan);
            }
        }
        result.sort(LibraryComparators.overdueOrder(today));
        return result;
    }

    public List<LibraryItem> getAllItems() {
        List<LibraryItem> result = new ArrayList<>(items.values());
        result.sort(LibraryComparators.ITEM_BY_ID);
        return result;
    }

    public String getStatus(LibraryItem item) {
        if (!(item instanceof Borrowable)) {
            return "NOT_BORROWABLE";
        }
        Loan loan = loans.get(item.getId());
        if (loan == null) {
            return "AVAILABLE";
        }
        return "ON_LOAN|" + loan.getMember().getId();
    }

    public Loan getLoanOf(String itemId) {
        return loans.get(itemId);
    }

    private LibraryItem findItem(String id) throws ItemNotFoundException {
        LibraryItem item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException(id);
        }
        return item;
    }

    private Member findMember(String id) throws MemberNotFoundException {
        Member member = members.get(id);
        if (member == null) {
            throw new MemberNotFoundException(id);
        }
        return member;
    }

    private int countLoansOf(Member m) {
        int count = 0;
        for (Loan loan : loans.values()) {
            if (loan.getMember() == m) {
                count++;
            }
        }
        return count;
    }

    private Loan issue(Member m, Borrowable b) {
        Loan loan = new Loan(b, m, today + m.getLoanDays());
        loans.put(b.getId(), loan);
        return loan;
    }

    private Member pollNextEligible(Queue<Member> q) {
        for (Member m : q) {
            if (countLoansOf(m) < m.getMaxItems()) {
                q.remove(m);
                return m;
            }
        }
        return null;
    }
}
