public enum CardDuration {
    TEN_DAYS(10, "На 10 днів"),
    ONE_MONTH(30, "На місяць");

    private final int days;
    private final String title;

    CardDuration(int days, String title) {
        this.days = days;
        this.title = title;
    }

    public int getDays() {
        return days;
    }

    public String getTitle() {
        return title;
    }
}
