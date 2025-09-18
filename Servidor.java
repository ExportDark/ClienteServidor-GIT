
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Servidor {

    public static void main(String[] args) throws IOException {
        ServerSocket socketEspecialito = new ServerSocket(8080);
        System.out.println("Servidor listo en puerto 8080...");
        Socket cliente = socketEspecialito.accept();

        PrintWriter escritor = new PrintWriter(cliente.getOutputStream(), true);
        BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

        RandomAccessFile usersTxt = new RandomAccessFile(new File("usuarios.txt"), "rw");
        RandomAccessFile msgTxt = new RandomAccessFile(new File("mensajes.txt"), "rw");

        String usuarioActual = "noobmaster69";
        var salir = false;
        var app = true;
        String user;
        String psw;
        var log = false;
        while (!salir) {

            escritor.println("===Bienvenido===\n1.Iniciar Sesion\n2.Registrarse\n3.Salir");
            int opcion = 0;
            try {
                opcion = Integer.valueOf(lector.readLine());
            } catch (Exception e) {
            }

            switch (opcion) {
                case 1: //login
                    escritor.println("Ingresa tu user: ");
                    user = lector.readLine();
                    escritor.println("Ingresa tu password: ");
                    psw = lector.readLine();

                    String lineaBase;
                    usersTxt.seek(0);
                    while ((lineaBase = usersTxt.readLine()) != null && !log) {
                        String[] partes = lineaBase.split("_");
                        if (partes.length == 2) {
                            String archivoUser = partes[0].trim();
                            String archivoPsw = partes[1].trim();

                            if (archivoUser.equals(user) && archivoPsw.equals(psw)) {
                                usuarioActual = archivoUser;
                                escritor.println("Sesion iniciada!\n");
                                log = true;
                                app = true;
                            }
                        }
                    }
                    if (!log) {
                        escritor.println("usr o psw incorrectos!\n");
                    }

                    break;
                case 2:
                    //registrarse
                    escritor.println("===Registro===");
                    escritor.println("Ingresa tu user: ");
                    user = lector.readLine();
                    escritor.println("Ingresa tu password:");
                    psw = lector.readLine();
                    usuarioActual = user;

                    usersTxt.seek(usersTxt.length());
                    usersTxt.writeBytes(user.trim() + "_" + psw.trim() + "\n");
                    escritor.println("Usuario registrado con exito.");
                    log = true;
                    app = true;
                    break;

                default:

            }
            while (app && log) {
                escritor.println("==Aplicacion de Mensajes===\n1.Listar Contactos\n2.Leer Mensajes\n3.Borrar Mensajes\n4.Enviar Mensaje\n5.Agregar Contacto\n6.Salir");
                int opcionApp = 0;
                try {
                    opcionApp = Integer.valueOf(lector.readLine());
                } catch (Exception e) {
                    
                }
                String lineaBase;
                switch (opcionApp) {
                    case 1: //Listar Usuarios
                        String Usuarios = "";
                        lineaBase = "";
                        usersTxt.seek(0);
                        while ((lineaBase = usersTxt.readLine()) != null) {
                            String[] partes = lineaBase.split("_");
                            if (partes.length == 2) {
                                //quitar al usuario actual de users
                                Usuarios += partes[0] + "\n"; //Usuario + psw
                            }
                        }
                        escritor.println("lista de usuarios:\n" + Usuarios);

                        break;

                    case 2: //Leer mensajes
                        String archivoMensajes = "";
                        lineaBase = "";
                        msgTxt.seek(0);
                        while ((lineaBase = msgTxt.readLine()) != null) {
                            String[] partes = lineaBase.split("_");
                            if (partes.length == 3) {
                                if (usuarioActual.equals(partes[0])) { //solo los de usuario actual
                                    archivoMensajes += "De: " + partes[1] + ", Te Envia: " + partes[2] + "\n"; // 1 emisor, 2 contenido
                                }
                            }
                        }
                        if (!archivoMensajes.equals("")) {
                            escritor.println(archivoMensajes + "\n");
                        } else {
                            escritor.println("no tienes mensajes nuevos...\n");
                        }
                        break;
                    case 3: //Borrar Mensajes
                        escritor.println("Opcion:\n1.Borrar Por Indice\n2.Borrar Todo\n3.Cancelar");
                        String opcionBorrado = lector.readLine();
                        if (opcionBorrado.equals("1")) {
                            escritor.println("Ingresa Indice: ");
                            int indice = 0;
                            try {
                                indice = Integer.valueOf(lector.readLine());
                            } catch (Exception e) {
                            }
                            msgTxt.seek(indice);

                            lineaBase = "";
                            int posicion = 0;
                            msgTxt.seek(0);
                            while ((lineaBase = msgTxt.readLine()) != null) {
                                posicion += lineaBase.length() - 1;
                                String[] partes = lineaBase.split("_");
                                if (partes.length == 3) {
                                    if (usuarioActual.equals(partes[0])) { //solo los de usuario actual
                                        escritor.println(msgTxt.getFilePointer());
                                        indice--;
                                        escritor.println(msgTxt.getFilePointer());
                                        if (indice == 0) {
                                            escritor.println("mensaje a eliminar: ->" + " De: " + partes[1] + ", Te Envia: " + partes[2]);
                                            //agregar para confirmar (opcional)
                                            msgTxt.seek((msgTxt.getFilePointer()) - (lineaBase.length() + 1));
                                            msgTxt.writeBytes("#".repeat(lineaBase.length()));
                                        }
                                    }
                                }
                            }
                        } else if (opcionBorrado.equals("2")) {

                            msgTxt.seek(0);
                            while ((lineaBase = msgTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("_");
                                if (partes.length == 3) {
                                    if (usuarioActual.equals(partes[0])) { //solo los de usuario actual
                                        escritor.println("mensaje a eliminar: ->" + " De: " + partes[1] + ", Te Envia: " + partes[2] + "\n");
                                        //agregar para confirmar (opcional)
                                        msgTxt.seek((msgTxt.getFilePointer()) - (lineaBase.length() + 1));
                                        msgTxt.writeBytes("#".repeat(lineaBase.length()));
                                        escritor.println(msgTxt.readLine());
                                    }
                                }
                            }
                        }

                        break;

                    case 4: //Enviar Mensajes
                        escritor.println("Ingresa El Destinatario: ");
                        String destino = lector.readLine();
                        escritor.println("Ingresa El Mensaje: ");
                        String mensaje = lector.readLine();

                        msgTxt.seek(msgTxt.length());
                        msgTxt.writeBytes(destino + "_" + usuarioActual + "_" + mensaje + "\n");
                        escritor.println("Mensaje Enviado Con Exito!\n");

                        break;
                    case 5:
                        escritor.println("===Agregar Contacto===\nIngresa Usuario: ");
                                                
                        break;
                    case 6:
                        escritor.println("Cerrando Sesion...\nHasta luego.\n");
                        app = false;
                        log = false;
                        break;
                    default:
                        throw new AssertionError();
                }

            }

        }
//            if (opcion.equals("si")) {
//                while (true) {
//                    escritor.println("Ingresa tu user: ");
//                    String user = lector.readLine();
//                    escritor.println("Ingresa tu password: ");
//                    String psw = lector.readLine();
//
//                    //login
//                    try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "r")) {
//                        String lineaBase;
//                        while ((lineaBase = x.readLine()) != null) {
//                            String[] partes = lineaBase.split("_");
//                            if (partes.length == 2) {
//                                String archivoUser = partes[0].trim();
//                                String archivoPsw = partes[1].split(",")[0];
//
//                                if (archivoUser.equals(user) && archivoPsw.equals(psw)) {
//                                    sesion = true;
//                                    usuarioActual = archivoUser;
//                                    escritor.println("Sesion iniciada!\n");
//                                    break;
//                                }
//                            }
//                        }
//                    }
//
//                }
//
//            } else if (opcion.equals("no")) {
//                // registrarse
//                escritor.println("Registrate");
//                escritor.println("Ingresa tu user: ");
//                String user = lector.readLine();
//                escritor.println("Ingresa tu password: ");
//                String psw = lector.readLine();
//                usuarioActual = user;
//                try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "rw")) {
//                    x.seek(x.length());
//                    x.writeBytes(user.trim() + "_" + psw.trim() + ",$" + "\n");
//                }
//                escritor.println("Usuario registrado con exito.");
//                sesion = true;
//            } else {
//                escritor.println("Opcion no valida");
//            }
//            if (sesion) {
//                //milton_master,Mango/hola papi-Cesar/hola menso
//                //leer mensajes de quien y contenido
//                while (true) {
//
//                    escritor.println("===Menu===\n"
//                            + "1.Listar Usuarios\n"
//                            + "2.Leer Mensajes\n"
//                            + "3.Enviar Mensaje\n"
//                            + "4.Cerrar Sesion\n");
//                    int opcionMenu = Integer.valueOf(lector.readLine());
//
//                    switch (opcionMenu) {
//                        case 1:
//                            String Usuarios = "";
//                            try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "r")) {
//                                String lineaBase;
//                                while ((lineaBase = x.readLine()) != null) {
//                                    String[] partes = lineaBase.split(",");
//                                    if (partes.length == 2) {
//                                        Usuarios += partes[0].split("_")[0] + "\n"; //Usuario + psw
//                                    }
//                                }
//                            }
//                            escritor.println("lista de usuarios:\n" + Usuarios);
//                            break;
//
//                        case 2:
//                            String archivoMensajes = "";
//                            try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "r")) {
//                                String lineaBase;
//                                while ((lineaBase = x.readLine()) != null) {
//                                    String[] partes = lineaBase.split(",");
//                                    if (partes.length == 2) {
//                                        if (usuarioActual.equals(partes[0].split("_")[0])) {
//                                            archivoMensajes += partes[1];
//                                        }
//                                    }
//                                }
//
//                            }
//                            String partes[] = archivoMensajes.split("£");
//                            for (String x : partes) {
//                                escritor.println("De " + x.split("/")[0].replace("$", "") + " te envia: " + x.split("/")[1].replace("£", ""));
//                            }
//                            escritor.println("\n");
//                            break;
//
//                        case 3:
//                            escritor.println("Ingresa El Destinatario: ");
//                            String destino = lector.readLine();
//                            escritor.println("Ingresa El Mensaje: ");
//                            String mensaje = lector.readLine();
//
//                            try (RandomAccessFile x = new RandomAccessFile(new File("archivito.txt"), "rw")) {
//                                String lineaBase;
//                                int posicion = 0;
//                                while ((lineaBase = x.readLine()) != null) {
//                                    posicion += lineaBase.length();
//                                    partes = lineaBase.split(",");
//                                    if (partes.length == 2) {
//                                        if (destino.equals(partes[0].split("_")[0])) {
//                                            posicion += partes[1].length();
//                                            x.seek(posicion + 1);
//                                            x.writeBytes(mensaje + "£");
//
//                                            escritor.println("Mensaje Enviado Con Exito!");
//                                        }
//                                        //Usuario + psw
//                                    }
//                                }
//                                x.close();
//                            }
//
//                            break;
//
//                        case 4:
//
//                            break;
//                        default:
//                            throw new AssertionError();
//                    }
//                }
//
//            } else {
//                escritor.println("Sesion no iniciada!");
//            }

    }

}
