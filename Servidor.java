
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    public static void main(String[] args) throws IOException {
        ServerSocket socketEspecialito = new ServerSocket(8080);
        System.out.println("Servidor listo en puerto 8080...");
        Socket cliente = socketEspecialito.accept();

        PrintWriter escritor = new PrintWriter(cliente.getOutputStream(), true);
        BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

        while (true) {
            int intentos = 3;
            int numerito = (int) (Math.random() * 10);
            boolean acertado = false;

            escritor.println("==== Adivina El Numero ====");
            escritor.println("He pensado un numero del 0 al 9. ¡Adivina!");

            while (intentos > 0) {
                escritor.println("Te quedan " + intentos + " intentos. Ingresa un numero:");
                String linea = lector.readLine();
                if (linea == null) {
                    break; 
                }
                int entrada;
                try {
                    entrada = Integer.parseInt(linea.trim());
                } catch (NumberFormatException e) {
                    escritor.println("ERROR: no es un numero valido");
                    continue; 
                }

                if (entrada > numerito) {
                    escritor.println("El numero es menor");
                } else if (entrada < numerito) {
                    escritor.println("El numero es mayor");
                } else {
                    escritor.println("¡Acertaste!");
                    acertado = true;
                    break;
                }

                intentos--;
            }

            if (!acertado) {
                escritor.println("No acertaste, el numero era: " + numerito);
            }
            escritor.println("¿Quieres jugar otra vez? (si/no)");

            String seguir = lector.readLine();
            if (seguir == null || seguir.equalsIgnoreCase("no")) {
                escritor.println("thank u for playing my game!");
                break;
            }
        }

        cliente.close();
        socketEspecialito.close();
    }
}
