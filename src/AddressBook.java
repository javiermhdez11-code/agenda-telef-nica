import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class AddressBook implements IAddressBook {
    // Definimos la carpeta y el nombre del archivo
    private static final String FILE_NAME = "contacts.csv";
    private static final String DATA_FOLDER = "data";
    // Usamos Paths.get() para construir la ruta del archivo (Path), para que el sistema pueda ser ejecutada en cualquier sistema operativo
    private static final Path FILE_PATH = Paths.get(DATA_FOLDER, FILE_NAME);

    // El HashMap almacena los contactos: <Número, Nombre>
    private Map<String, String> contacts;

    public AddressBook() {
        this.contacts = new HashMap<>();
        // 2. Carga los datos, sabiendo que la ruta existe
        load();
    }

    // Método para cargar los contactos desde el archivo CSV
    @Override
    public void load(){
        //Limpiamos el mapa anres de cargar nuevos datos
        contacts.clear();

        if (!Files.exists(FILE_PATH)){
            System.out.println("Archivo de contactos no encontrado en '" + FILE_PATH); return;
        }

        try(CSVReader reader = new CSVReaderBuilder(Files.newBufferedReader(FILE_PATH))
                .withSkipLines(1)
                .build()){

            //Leemos todas las lineas del CSV a una lista de arrays de String
            java.util.List<String[]> allData = reader.readAll();
            for (String[] row : allData){
                //EL array de la fila sera: [Numero, Nombre]
                if (row.length == 2){
                    contacts.put(row[0].trim(),row[1].trim());
                }
            }
            System.out.println(contacts.size() + " contactos cargados exitosamente.");
        } catch (Exception e) {
            System.err.println("Error al cargar los contactos: " + e.getMessage());
        }
    }

    // Método para guardar los contactos en el archivo CSV
    @Override
    public void save(){
        //Preparamos la carpeta inmediatamente para que el sistema tanga mas fluidez
        createFile();

        try(CSVWriter writer = new CSVWriter(Files.newBufferedWriter(FILE_PATH))){
            //1. Agregar el Encabezado
            String[] header = {"Número", "Nombre"};
            writer.writeNext(header);

            //2. Preparar los Datos
            for(Map.Entry<String, String> entry : contacts.entrySet()){
                //Crear la fila [Numero, Nombre]
                String[] row = new String[]{entry.getKey(), entry.getValue()};
                writer.writeNext(row);//Escribe la fila del contacto
            }

            System.out.println("Cambios guardados en " + FILE_PATH.getFileName());
        } catch (Exception e) {
            System.err.println("Error al guardar los contactos: " + e.getMessage());
        }
    }

    // Método para crear un nuevo contacto
    @Override
    public void create(String number, String name) {
        if (contacts.containsKey(number)) {
            System.out.println("El número " + number + " ya está asociado a " + contacts.get(number) + ".");
            return;
        }
        contacts.put(number, name);
        System.out.println("Contacto '" + name + "' agregado.");

        //Guardar inmediatamente cuando se crea un contacto
        save();

    }

    // Método para borrar un contacto
    @Override
    public void delete(String number) {
        if (contacts.containsKey(number)) {
            String name = contacts.remove(number);
            System.out.println("Contacto '" + name + "' con número " + number + " eliminado.");
        } else {
            System.out.println("Número " + number + " no encontrado en la agenda.");
        }
        //Guardar inmediatamente cuando se eimine un conatacto
        save();
    }

    // Método para mostrar los contactos de la agenda
    @Override
    public void list() {
        if (contacts.isEmpty()) {
            System.out.println("\n--- La agenda telefónica está vacía. ---");
            return;
        }

        System.out.println("\n--- Contactos ---");
        System.out.println("Total: " + contacts.size() + " contactos.");
        // Iterar el HashMap y mostrar el formato {Número} : {Nombre} [cite: 23]
        for (Map.Entry<String, String> entry : contacts.entrySet()) {
            // Formato solicitado: {Número} : {Nombre} [cite: 24]
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
        System.out.println("-----------------");
    }

    private void createFile() {
        // 1. Obtener la ruta del directorio padre (la carpeta 'data')
        Path dirPath = FILE_PATH.getParent();

        // -- Paso 1: Asegurar que el DIRECTORIO exista --
        if (dirPath != null && !Files.exists(dirPath)) {
            try {
                // Crea la carpeta 'data'
                Files.createDirectories(dirPath);
                System.out.println("Carpeta '" + DATA_FOLDER + "' creada.");
            } catch (IOException e) {
                System.err.println("Error crítico al crear la carpeta '" + DATA_FOLDER + "': " + e.getMessage());
                throw new RuntimeException("No se pudo iniciar el sistema de archivos de la agenda.", e);
            }
        }

        // -- Paso 2: Asegurar que el ARCHIVO exista --
        if (!Files.exists(FILE_PATH)) {
            try {
                // Crea el archivo 'contacts.csv' dentro de la carpeta 'data'
                // Este método crea un archivo vacío
                Files.createFile(FILE_PATH);
                System.out.println("Archivo de contactos vacío creado: " + FILE_PATH.getFileName());

                // Escribir la cabecera inmediatamente si el archivo acaba de ser creado
                //writeInitialHeader();

            } catch (IOException e) {
                System.err.println("Error al crear el archivo de contactos: " + e.getMessage());
                throw new RuntimeException("No se pudo crear el archivo de datos.", e);
            }
        }
    }

    // Método auxiliar para escribir la cabecera inicial si el archivo no existía
    private void writeInitialHeader() throws IOException {
        try (CSVWriter writer = new CSVWriter(Files.newBufferedWriter(FILE_PATH))) {
            String[] header = {"Número", "Nombre"};
            writer.writeNext(header);
        }
    }



}
