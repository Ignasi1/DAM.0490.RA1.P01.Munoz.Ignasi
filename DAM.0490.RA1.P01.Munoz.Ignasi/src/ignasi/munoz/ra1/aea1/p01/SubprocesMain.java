package ignasi.munoz.ra1.aea1.p01;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Demana contingut, ruta de carpeta i nom de fitxer per consola i escriu el
 * text executant una comanda del sistema operatiu amb ProcessBuilder.
 */
public class SubprocesMain {

    public static void main(String[] args) {
        System.out.println("=== Escriptura a fitxer via subprocés ===");

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.print("Contingut: ");
            String contingut = scanner.nextLine();

            System.out.print("Ruta de carpeta: ");
            String rutaCarpeta = scanner.nextLine();

            System.out.print("Nom del fitxer (ex: sortida.txt): ");
            String nomFitxer = scanner.nextLine();

            if (nomFitxer == null || nomFitxer.isBlank()) {
                System.err.println("El nom del fitxer no pot estar buit.");
                return;
            }

            Path carpeta;
            if (rutaCarpeta == null || rutaCarpeta.isBlank()) {
                carpeta = Path.of("").toAbsolutePath().normalize();
            } else {
                carpeta = Path.of(rutaCarpeta);
            }

            if (!Files.isDirectory(carpeta)) {
                System.err.println("La ruta indicada no és una carpeta vàlida: " + carpeta);
                return;
            }

            Path path = carpeta.resolve(nomFitxer);
            String rutaFitxer = path.toString();

            ProcessBuilder pb = new ProcessBuilder(
                    "powershell",
                    "-NoProfile",
                    "-Command",
                    "Set-Content -LiteralPath $env:TARGET_FILE_PATH -Value $env:TARGET_TEXT -Encoding UTF8");
            pb.environment().put("TARGET_FILE_PATH", rutaFitxer);
            pb.environment().put("TARGET_TEXT", contingut);

            Process process = pb.start();

            StringBuilder sortidaError = new StringBuilder();
            try (BufferedReader errReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                String linia;
                while ((linia = errReader.readLine()) != null) {
                    if (!sortidaError.isEmpty()) {
                        sortidaError.append(System.lineSeparator());
                    }
                    sortidaError.append(linia);
                }
            }

            int codi = process.waitFor();
            System.out.println("Codi de sortida del subprocés: " + codi);

            if (codi == 0) {
                System.out.println("Fitxer escrit correctament a: " + rutaFitxer);
            } else {
                System.err.println("Error escrivint el fitxer.");
                if (!sortidaError.isEmpty()) {
                    System.err.println("Detall: " + sortidaError);
                }
            }
        } catch (Exception e) {
            System.err.println("Error executant el subprocés: " + e.getMessage());
        }
    }
}
