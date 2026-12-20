public abstract class Employee {
    public final int ssNo;
    public final String name;
    public final String email;

    protected Employee(int ssNo, String name, String email) {
        if (ssNo <= 0 || name.isBlank() || !email.contains("@"))
            throw new IllegalArgumentException("Проверьте код, имя и адрес почты");
        this.ssNo = ssNo;
        this.name = name;
        this.email = email;
    }
}
