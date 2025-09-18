
import java.io.*;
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
                    || lineaServidor.toLowerCase().contains("salir")
                    || lineaServidor.toLowerCase().contains("3.cancelar")
                    || lineaServidor.toLowerCase().contains("(si/no)")
                    || lineaServidor.toLowerCase().contains("cerrar")) {

                String entrada = teclado.readLine();
                if (entrada != null) {
                    escritor.println(entrada);
                }
            }
        }

        socket.close();
    }
}
