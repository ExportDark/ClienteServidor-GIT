
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Random;

public class Servidor {

    public static void main(String[] args) throws IOException {
        ServerSocket socketEspecialito = new ServerSocket(8080);
        System.out.println("Servidor listo en puerto 8080...");
        Socket cliente = socketEspecialito.accept();

        PrintWriter escritor = new PrintWriter(cliente.getOutputStream(), true);
        BufferedReader lector = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

        RandomAccessFile usersTxt = new RandomAccessFile(new File("usuarios.txt"), "rw");
        RandomAccessFile msgTxt = new RandomAccessFile(new File("mensajes.txt"), "rw");
        RandomAccessFile amigosTxt = new RandomAccessFile(new File("amigos.txt"), "rw");
        Random random = new Random();
        String usuarioActual = "noobmaster69";
        String codigoAmigo = "ROCKETMAN";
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
                            String archivoUser = partes[0];
                            String archivoPsw = partes[1].split("#")[0];
                            if (archivoUser.equals(user) && archivoPsw.equals(psw)) {
                                usuarioActual = archivoUser;
                                codigoAmigo = lineaBase.split("#")[1];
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

                    int codigoContacto = random.nextInt(0x100000);
                    codigoAmigo = String.format("%05X", codigoContacto);
                    usersTxt.seek(usersTxt.length());
                    usersTxt.writeBytes(user + "_" + psw + "#" + codigoAmigo + "\n");
                    escritor.println("Usuario registrado con exito.");
                    log = true;
                    app = true;
                    break;

                default:

            }
            while (app && log) {
                escritor.println("==Aplicacion de Mensajes===    #" + codigoAmigo + "\n1.Listar Amigos\n2.Leer Mensajes\n3.Borrar Mensajes\n4.Enviar Mensaje\n5.Agregar Contacto\n6.Salir");
                int opcionApp = 0;
                try {
                    opcionApp = Integer.valueOf(lector.readLine());
                } catch (Exception e) {

                }
                String lineaBase;
                switch (opcionApp) {
                    case 1: //Listar Amigos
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
                        }//escritor.println("lista de Amigos:(codigos)\n" + codigosAmigos);
                        //traducir codigos a usernames
                        String Usuarios = "";
                        lineaBase = "";
                        usersTxt.seek(0);
                        while ((lineaBase = usersTxt.readLine()) != null) {
                            String[] partes = lineaBase.split("_");
                            String[] codigoPartes = codigosAmigos.split("#");
                                String archivoUser = partes[0];
                                String archivoCodigo = partes[1].split("#")[1];
                            if (partes.length == 2) {
                               for(String p:codigoPartes){
                                   if (p.equals(archivoCodigo)) {
                                       Usuarios += archivoUser + "\n"; //Usuario + psw
                                   }
                               }
                                //quitar al usuario actual de users

                            }
                        }
                        if (!Usuarios.equals("")) {
                            escritor.println("lista de amigos:\n" + Usuarios);
                        }else{
                            escritor.println("aun no tienes amigos :(\n");
                        }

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
                        escritor.println("===Agregar Contacto===\nIngresa Codigo de Amigo: ");
                        String codigoAgregar = lector.readLine();
                        lineaBase = "";
                        usersTxt.seek(0);
                        boolean codigoAmigoEncontrado = false;
                        while ((lineaBase = usersTxt.readLine()) != null) {
                            String[] partes = lineaBase.split("#");
                            if (partes.length == 2) {
                                String archivoUser = partes[0].split("_")[0];
                                String archivoCodigo = partes[1];
                                if ( codigoAgregar.equals(archivoCodigo)) {
                                    escritor.println("Se Agrego al Usuario: "+archivoUser+"\n");
                                    amigosTxt.seek(amigosTxt.length());
                                    amigosTxt.writeBytes(codigoAmigo+"#"+codigoAgregar+"\n");
                                    codigoAmigoEncontrado = true;
                                }
                            }
                        }
                        if (!codigoAmigoEncontrado) {
                            escritor.println("no se encontraron coincidencias con: "+codigoAgregar+" ...\n");
                        }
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

    }

}
