
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Random;

public class Servidor {

    static ServerSocket socketEspecialito;
    static Socket cliente;
    static PrintWriter escritor;
    static BufferedReader lector;

    static RandomAccessFile usersTxt;
    static RandomAccessFile msgTxt;
    static RandomAccessFile amigosTxt;
    static String usuarioActual;
    static String codigoAmigo;
    static String VERDE;
    static String ROJO;
    static String CIAN = "\u001B[36m";
    static String RESET;
    static boolean salir;
    static boolean app;
    static boolean login;
    static String usr;
    static String psw;
    static String lineaBase;
    static Random random;
    static String archivoMensajes;
    static String usrDel;
    static String msgDel;
    static String amigosDel;

    public Servidor() throws IOException {
        socketEspecialito = new ServerSocket(8080);
        cliente = socketEspecialito.accept();
        escritor = new PrintWriter(cliente.getOutputStream(), true);
        lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
        usersTxt = new RandomAccessFile(new File("usuarios.txt"), "rw");
        msgTxt = new RandomAccessFile(new File("mensajes.txt"), "rw");
        amigosTxt = new RandomAccessFile(new File("amigos.txt"), "rw");
        usuarioActual = "noobmaster69";
        codigoAmigo = "ROCKETMAN";
        VERDE = "\u001B[32m";
        ROJO = "\u001B[31m";
        RESET = "\u001B[0m";
        salir = false;
        app = false;
        login = false;
        random = new Random();
        archivoMensajes = "mensajito";
        usrDel = "NOBODY_AAAAAA#00000";
        msgDel = "NOBODY_NOBODY_MSG";
        amigosDel = "FFFFF#00000";
    }

    public static boolean buscarUsr(String usr) throws IOException {
        lineaBase = "";
        usersTxt.seek(0);
        while ((lineaBase = usersTxt.readLine()) != null) {
            String[] partes = lineaBase.split("_");
            if (partes.length == 2) {
                if (usr.equals(partes[0])) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean login(String usr, String psw) throws IOException {
        lineaBase = "";
        usersTxt.seek(0);
        while ((lineaBase = usersTxt.readLine()) != null && !login) {
            String[] partes = lineaBase.split("_");
            if (partes.length == 2) {
                String archivoUser = partes[0];
                String archivoPsw = partes[1].split("#")[0];
                if (archivoUser.equals(usr) && archivoPsw.equals(psw)) {
                    usuarioActual = archivoUser;
                    codigoAmigo = lineaBase.split("#")[1];
                    escritor.println(VERDE + "Sesion iniciada!\n" + RESET);
                    login = true;
                    app = true;
                    return true;
                }
            }
        }
        if (!login) {
            escritor.println(CIAN + "usr o psw incorrectos!\n" + RESET);
            return false;
        }
        return false;
    }

    public static boolean register(String usr, String psw) throws IOException {
        if (!buscarUsr(usr)) {
            usuarioActual = usr;
            int codigoContacto = random.nextInt(0x100000);
            codigoAmigo = String.format("%05X", codigoContacto);
            usersTxt.seek(usersTxt.length());
            usersTxt.writeBytes(usr + "_" + psw + "#" + codigoAmigo + "\n");
            escritor.println(VERDE + "Usuario registrado con exito." + RESET);
            login = true;
            app = true;
            return true;
        }
        escritor.println(CIAN + "Error: Usuario ya en uso...\n" + RESET);
        return false;
    }

    public static void main(String[] args) throws IOException {
        Servidor x = new Servidor();
        while (!salir) {
            escritor.println("===Bienvenido===\n1.Iniciar Sesion\n2.Registrarse\n3.Salir");
            int opcion = 0;
            try {
                opcion = Integer.valueOf(lector.readLine());
            } catch (Exception e) {
            }

            switch (opcion) {
                case 1:
                    //login
                    escritor.println("Ingresa tu user: ");
                    usr = lector.readLine();
                    escritor.println("Ingresa tu password: ");
                    psw = lector.readLine();

                    login(usr, psw);

                    break;
                case 2:
                    //registrarse

                    escritor.println("===Registro===");
                    escritor.println("Ingresa tu user: ");
                    usr = lector.readLine();
                    escritor.println("Ingresa tu password:");
                    psw = lector.readLine();
                    register(usr, psw);

                    break;

                default:

            }

            while (app && login) {
                escritor.println("==Aplicacion de Mensajes===    #" + codigoAmigo + "\n1.Listar Amigos\n2.Leer Mensajes\n3.Enviar Mensaje\n4.Borrar Mensajes\n5.Agregar Amigos\n6.Borrar Cuenta\n7.Cerrar Sesion\n");
                int opcionApp = 0;
                try {
                    opcionApp = Integer.valueOf(lector.readLine());
                } catch (Exception e) {
                }
                lineaBase = "";
                switch (opcionApp) {
                    case 1:
                        //Listar Amigos
                        lineaBase = "";
                        String codigosAmigos = "";
                        amigosTxt.seek(0);
                        while ((lineaBase = amigosTxt.readLine()) != null) {
                            String[] partes = lineaBase.split("#");
                            if (partes.length == 2) {
                                //quitar al usuario actual de users
                                if (codigoAmigo.equals(partes[0])) {
                                    codigosAmigos += partes[1] + "#";
                                }
                            }
                        }
                        String Usuarios = "";
                        if (!codigosAmigos.equals("")) {
                            //traducir codigos a usernames
                            lineaBase = "";
                            usersTxt.seek(0);
                            while ((lineaBase = usersTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("_");
                                String[] codigoPartes = codigosAmigos.split("#");
                                String archivoUser = partes[0];
                                String archivoCodigo = partes[1].split("#")[1];
                                if (partes.length == 2) {
                                    for (String p : codigoPartes) {
                                        if (p.equals(archivoCodigo)) {
                                            Usuarios += archivoUser + "\n"; //Usuario + psw
                                        }
                                    }
                                }
                            }
                        }

                        if (!Usuarios.equals("")) {
                            escritor.println("lista de amigos:\n" + Usuarios);
                        } else {
                            escritor.println("aun no tienes amigos :(\n");
                        }

                        break;

                    case 2:
                        //Leer mensajes
                        archivoMensajes = "";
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
                    case 3:
                        //Enviar Mensajes
                        escritor.println("Ingresa El Destinatario: ");
                        String destino = lector.readLine();
                        if (buscarUsr(destino)) {
                            escritor.println("Ingresa El Mensaje: ");
                            String mensaje = lector.readLine();
                            msgTxt.seek(msgTxt.length());
                            msgTxt.writeBytes(destino + "_" + usuarioActual + "_" + mensaje + "\n");
                            escritor.println(VERDE + "Mensaje Enviado Con Exito!\n" + RESET);
                        } else {
                            escritor.println(CIAN + "usuario no encontrado..." + RESET);
                        }

                        break;
                    case 4:
                        //Borrar Mensajes
                        archivoMensajes = "";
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
                                                //agregar para confirmar (opcional)
                                                msgTxt.seek((msgTxt.getFilePointer()) - (lineaBase.length() + 1));
                                                msgTxt.writeBytes(msgDel);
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
                                            //agregar para confirmar (opcional)
                                            msgTxt.seek((msgTxt.getFilePointer()) - (lineaBase.length() + 1));
                                            msgTxt.writeBytes(msgDel);
                                        }
                                    }
                                }
                            }
                        } else {
                            escritor.println(ROJO + "no hay mensajes a borrar...\n" + RESET);
                        }

                        break;

                    case 5:
                        escritor.println("===Agregar Contacto===\nIngresa Codigo de Amigo: ");
                        String codigoAgregar = lector.readLine();
                        boolean codigoAmigoEncontrado = false;
                        if (!codigoAmigo.equals(codigoAgregar)) {
                            lineaBase = "";
                            usersTxt.seek(0);

                            while ((lineaBase = usersTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("#");
                                if (partes.length == 2) {
                                    String archivoUser = partes[0].split("_")[0];
                                    String archivoCodigo = partes[1];
                                    if (codigoAgregar.equals(archivoCodigo)) {
                                        escritor.println("Se Agrego al Usuario: " + archivoUser + "\n");
                                        amigosTxt.seek(amigosTxt.length());
                                        amigosTxt.writeBytes(codigoAmigo + "#" + codigoAgregar + "\n");
                                        codigoAmigoEncontrado = true;
                                    }
                                }
                            }
                        } else {
                            escritor.println("no te puedes agregar a ti mismo...\n");
                        }

                        if (!codigoAmigoEncontrado) {
                            escritor.println("no se encontraron coincidencias con: " + codigoAgregar + " ...\n");
                        }
                        break;
                    case 6:
                        escritor.println("==Borrar Cuenta==\n");
                        escritor.println("Confirmar (si/no)");
                        String confirmacion = lector.readLine();
                        if (confirmacion.equals("si")) {

                            //borrado en userstxt
                            usersTxt.seek(0);
                            while ((lineaBase = usersTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("_");
                                if (partes.length == 2) {
                                    //eliminar todos los mensajes (enviados y recibidos)
                                    if (usuarioActual.equals(partes[0])) { //solo los de usuario actual
                                        //agregar para confirmar (opcional)
                                        usersTxt.seek((usersTxt.getFilePointer()) - (lineaBase.length() + 1));
                                        usersTxt.writeBytes(usrDel);
                                    }
                                }
                            }
                            //borrado en msgtxt
                            msgTxt.seek(0);
                            while ((lineaBase = msgTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("_");
                                if (partes.length == 3) {
                                    //eliminar todos los mensajes (enviados y recibidos)
                                    if (usuarioActual.equals(partes[0]) || usuarioActual.equals(partes[1].split("_")[0])) { //solo los de usuario actual
                                        //agregar para confirmar (opcional)
                                        msgTxt.seek((msgTxt.getFilePointer()) - (lineaBase.length() + 1));
                                        msgTxt.writeBytes(msgDel);
                                    }
                                }
                            }
                            //borrado en amigostxt
                            amigosTxt.seek(0);
                            while ((lineaBase = amigosTxt.readLine()) != null) {
                                String[] partes = lineaBase.split("#");
                                if (partes.length == 2) {
                                    //eliminar todos los mensajes (enviados y recibidos)
                                    if (codigoAmigo.equals(partes[0]) || codigoAmigo.equals(partes[1])) { //solo los de usuario actual
                                        //agregar para confirmar (opcional)
                                        amigosTxt.seek((amigosTxt.getFilePointer()) - (lineaBase.length() + 1));
                                        amigosTxt.writeBytes(amigosDel);
                                    }
                                }
                            }
                        }
                        app = false;
                        login = false;
                        break;
                    case 7:
                        escritor.println("Cerrando Session...\nhasta luego\n");
                        app = false;
                        login = false;
                        break;
                    default:
                       
                }

            }

        }

    }

}
