public class Institute {
    public final String name;
    public final String address;

    public Institute(String name, String address) {
        if (name.isBlank() || address.isBlank()) throw new IllegalArgumentException("Укажите кафедру и адрес");
        this.name = name;
        this.address = address;
    }
}
