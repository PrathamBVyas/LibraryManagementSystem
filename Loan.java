public class Loan {
    private Borrowable item;
    private Member member;
    private int dueDay;

    public Loan(Borrowable item, Member member, int dueDay) {
        this.item = item;
        this.member = member;
        this.dueDay = dueDay;
    }

    public Borrowable getItem() {
        return item;
    }

    public Member getMember() {
        return member;
    }

    public int getDueDay() {
        return dueDay;
    }

    public boolean isOverdue(int today) {
        return today > dueDay;
    }

    public int daysLate(int today) {
        return Math.max(0, today - dueDay);
    }

    public int fine(int today) {
        return daysLate(today) * item.getFinePerDay();
    }
}
