
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Cliente {

    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 8080);
        PrintWriter escritor = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader lector = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

        String lineaServidor;
        while ((lineaServidor = lector.readLine()) != null) {
            System.out.println(lineaServidor);
            if (lineaServidor.toLowerCase().contains("ingresa")
                    || lineaServidor.toLowerCase().contains("¿quieres")) {
                String entrada = teclado.readLine();
                escritor.println(entrada);

                if (entrada.equalsIgnoreCase("no") || entrada.equalsIgnoreCase("fin")) {
                    break;
                }
            }
        }

        socket.close();
    }
}
