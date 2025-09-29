import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        IAddressBook addressBook = new AddressBook(); // Carga los contactos al inicio

        int choice = -1;

        while (choice != 4) {
            System.out.println("\n--- Agenda Telefónica ---");
            System.out.println("1. Listar Contactos");   // [cite: 19]
            System.out.println("2. Crear Nuevo Contacto"); // [cite: 20]
            System.out.println("3. Borrar Contacto");    // [cite: 21]
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");

            try {
                choice = scanner.nextInt();
                scanner.nextLine(); // Consumir la línea después del entero

                switch (choice) {
                    case 1:
                        addressBook.list(); // Mostrar contactos
                        break;
                    case 2:
                        createContact(scanner, addressBook); // Crear contacto
                        break;
                    case 3:
                        deleteContact(scanner, addressBook); // Borrar contacto
                        break;
                    case 4:
                        System.out.println("Agenda cerrada. ¡Adiós!");
                        break;
                    default:
                        System.out.println("Opción no válida. Intente de nuevo.");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("Entrada no válida. Por favor, ingrese un número.");
                scanner.nextLine(); // Limpiar el buffer de entrada
                choice = -1;
            }
        }
        scanner.close();
    }

    private static void createContact(Scanner scanner, IAddressBook addressBook) {
        System.out.print("Ingrese el número telefónico (será la llave): "); // 
        String number = scanner.nextLine().trim();

        System.out.print("Ingrese el nombre del contacto: ");
        String name = scanner.nextLine().trim();

        if (number.isEmpty() || name.isEmpty()) {
            System.out.println("El número y el nombre no pueden estar vacíos.");
            return;
        }
        addressBook.create(number, name);
    }

    private static void deleteContact(Scanner scanner, IAddressBook addressBook) {
        System.out.print("Ingrese el número telefónico del contacto a ELIMINAR: "); // [cite: 26]
        String number = scanner.nextLine().trim();

        if (number.isEmpty()) {
            System.out.println("El número no puede estar vacío.");
            return;
        }

        addressBook.delete(number);
    }
}