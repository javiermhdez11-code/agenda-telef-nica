public interface IAddressBook {
    // Métodos de Persistencia
    void load();
    void save();

    // Métodos de Modificación
    void list();
    void create(String number, String name);
    void delete(String number);

}