public class Faculty extends Member {
    public Faculty(String id, String name) {
        super(id, name);
    }

    @Override
    public int getMaxItems() {
        return 5;
    }

    @Override
    public int getLoanDays() {
        return 30;
    }
}
