import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    public static void main(String[] args) throws IOException {
        ServerSocket socketEspecialito = new ServerSocket(8080);
        System.out.println("Servidor listo en puerto 8080...");
        Socket cliente = socketEspecialito.accept();

        PrintWriter escritor = new PrintWriter(cliente.getOutputStream(), true);
        BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

        boolean sesion = false;

        escritor.println("Iniciar Sesion?(si/no)");
        String opcion = lector.readLine().toLowerCase();

        if (opcion.equals("si")) {
            escritor.println("Ingresa tu user: ");
            String user = lector.readLine();
            escritor.println("Ingresa tu password: ");
            String psw = lector.readLine();

            try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "r")) {
                String lineaBase;
                while ((lineaBase = x.readLine()) != null) {
                    String[] partes = lineaBase.split(",");
                    if (partes.length == 2) {
                        String archivoUser = partes[0].trim();
                        String archivoPsw = partes[1].trim();

                        if (archivoUser.equals(user) && archivoPsw.equals(psw)) {
                            sesion = true;
                            escritor.println("Sesion iniciada!");
                            break;
                        }
                    }
                }
            }

            if (!sesion) {
                escritor.println("No se encontró coincidencia de usuario/contraseña");
            }

        } else if (opcion.equals("no")) {
            // registrarse
            escritor.println("Registrate");
            escritor.println("Ingresa tu user: ");
            String user = lector.readLine();
            escritor.println("Ingresa tu password: ");
            String psw = lector.readLine();

            try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "rw")) {
                x.seek(x.length());
                x.writeBytes(user.trim() + "," + psw.trim() + "\n");
            }
            escritor.println("Usuario registrado con exito.");
        } else {
            escritor.println("Opcion no valida");
        }

        // Si inició sesión, lanzamos el juego
        if (sesion) {
            while (true) {
                int intentos = 3;
                int numerito = (int) (Math.random() * 10);
                boolean acertado = false;

                escritor.println("==== Adivina El Numero ====");
                escritor.println("He pensado un numero del 0 al 9. Adivina!");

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
                        escritor.println("Acertaste!");
                        acertado = true;
                        break;
                    }
                    intentos--;
                }

                if (!acertado) {
                    escritor.println("No acertaste, el numero era: " + numerito);
                }
                escritor.println("Quieres jugar otra vez? (si/no)");

                String seguir = lector.readLine();
                if (seguir == null || seguir.equalsIgnoreCase("no")) {
                    escritor.println("Gracias por jugar mi juego. ¡Adios!");
                    break;
                }
            }
        } else {
            escritor.println("Sesion no iniciada!");
        }

        cliente.close();
        socketEspecialito.close();
    }
}
