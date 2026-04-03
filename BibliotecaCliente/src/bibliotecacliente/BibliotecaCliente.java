/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bibliotecacliente;

import bibliotecacomun.GestorBibliotecaIntf;
import bibliotecacomun.TLibro;
import bibliotecacomun.TDatosRepositorio;
import java.rmi.Naming;
import java.util.Scanner;

/**
 *
 * @author ivan
 */
public class BibliotecaCliente {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        try {
            // CONEXION CON EL SERVIDOR RMI 
            GestorBibliotecaIntf gestor = (GestorBibliotecaIntf) Naming.lookup("rmi://localhost:1099/GestorBiblioteca");
            Scanner scr = new Scanner(System.in);

            int opc = 0;
            int ida = -1;

            do {
                System.out.println("\nGESTOR BIBLIOTECARIO 2.0 (M. PRINCIPAL)");
                System.out.println("\n***************************************");
                System.out.println("\n1. M. ADMINISTRACIÓN");
                System.out.println("\n2. CONSULTA DE LIBROS");
                System.out.println("\n3. PRÉSTAMO DE LIBROS");
                System.out.println("\n4. DEVOLUCIÓN DE LIBROS");
                System.out.println("\n0.- SALIR");
                System.out.println("\nELIGE OPCIÓN: ");

                opc = Integer.parseInt(scr.nextLine());

                switch (opc) {
                    case 1:
                        System.out.println("\nINSERTE LA CONTRASEÑA DEL ADMINISTRADOR : ");
                        String password = scr.nextLine();

                        ida = gestor.Conexion(password);

                        if (ida > 0) {
                            System.out.println("\nCONTRASEÑA CORRECTA. ACCEDIENDO AL MENU DE ADMINISTRACIÓN\n");
                            Administracion(gestor, ida);

                            gestor.Desconexion(ida);
                            ida = -1;
                        } else {
                            System.out.println("\nCONTRASEÑA INCORRECTA\n");
                        }
                        break;

                    case 2:
                        // 2. CONSULTA DE LIBROS
                        System.out.println("INTRODUCE EL TEXTO A BUSCAR: "); 
                        String textoCons = scr.nextLine().toLowerCase();
                        
                        System.out.println("CÓDIGO DE CONSULTA"); 
                        System.out.println("I.- POR ISBN"); 
                        System.out.println("T. POR TÍTULO"); 
                        System.out.println("A.- POR AUTOR"); 
                        System.out.println("P. POR PAÍS"); 
                        System.out.println("D. POR IDIOMA"); 
                        System.out.println("*. POR TODOS LOS CAMPOS."); 
                        System.out.println("INTRODUCE CÓDIGO: "); 
                        String codCons = scr.nextLine().toUpperCase();
                        
                        int totalLibrosCons = gestor.NLibros(-1); // BUSCA EN TODOS LOS REPOSITORIOS 
                        
                        if (totalLibrosCons > 0) {
                            System.out.println("\nPOS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES"); 
                            
                            for (int i = 0; i < totalLibrosCons; i++) {
                                // DESCARGAMOS CON IDA = -1 PARA QUE PRE Y RES SEAN 0
                                TLibro lib = gestor.Descargar(-1, -1, i); 
                                if (lib != null) {
                                    boolean coincide = false;
                                    switch (codCons) {
                                        case "I": coincide = lib.getISBN().toLowerCase().contains(textoCons); break;
                                        case "T": coincide = lib.getTitulo().toLowerCase().contains(textoCons); break;
                                        case "A": coincide = lib.getAutor().toLowerCase().contains(textoCons); break;
                                        case "P": coincide = lib.getPais().toLowerCase().contains(textoCons); break;
                                        case "D": coincide = lib.getIdioma().toLowerCase().contains(textoCons); break;
                                        case "*": 
                                            coincide = lib.getISBN().toLowerCase().contains(textoCons) ||
                                                       lib.getTitulo().toLowerCase().contains(textoCons) ||
                                                       lib.getAutor().toLowerCase().contains(textoCons) ||
                                                       lib.getPais().toLowerCase().contains(textoCons) ||
                                                       lib.getIdioma().toLowerCase().contains(textoCons);
                                            break;
                                    }
                                    
                                    if (coincide) {
                                        String paisId = lib.getPais() + " (" + lib.getIdioma() + ")";
                                        System.out.println(i + " - " + lib.getTitulo() + " - " + lib.getAutor() + " - " + paisId + " - " + lib.getISBN() + " - " + lib.getAnio() + " - " + lib.getNoLibros() + " - " + lib.getNoPrestados() + " - " + lib.getNoListaEspera()); 
                                    }
                                }
                            }
                        } else {
                            System.out.println("LA BIBLIOTECA ESTÁ VACÍA.");
                        }
                        System.out.println("PULSA LA TECLA RETURN PARA CONTINUAR....."); 
                        scr.nextLine();
                        break;

                    case 3:
                        // 3. PRÉSTAMO DE LIBROS
                        System.out.println("INTRODUCE EL TEXTO A BUSCAR: "); 
                        String textoPrest = scr.nextLine().toLowerCase();
                        
                        System.out.println("CÓDIGO DE CONSULTA"); 
                        System.out.println("I. POR ISBN"); 
                        System.out.println("T. POR TITULO"); 
                        System.out.println("A. POR AUTOR"); 
                        System.out.println("P. POR PAIS"); 
                        System.out.println("D. POR IDIOMA"); 
                        System.out.println("*. POR TODOS LOS CAMPOS."); 
                        System.out.println("INTRODUCE CÓDIGO: "); 
                        String codPrest = scr.nextLine().toUpperCase();
                        
                        int totalLibrosPrest = gestor.NLibros(-1); // BUSCA EN LA MEZCLA ORDENADA 
                        
                        if (totalLibrosPrest > 0) {
                            System.out.println("\nPOS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES"); 
                            
                            for (int i = 0; i < totalLibrosPrest; i++) {
                                TLibro lib = gestor.Descargar(-1, -1, i); 
                                if (lib != null) {
                                    boolean coincide = false;
                                    switch (codPrest) {
                                        case "I": coincide = lib.getISBN().toLowerCase().contains(textoPrest); break;
                                        case "T": coincide = lib.getTitulo().toLowerCase().contains(textoPrest); break;
                                        case "A": coincide = lib.getAutor().toLowerCase().contains(textoPrest); break;
                                        case "P": coincide = lib.getPais().toLowerCase().contains(textoPrest); break;
                                        case "D": coincide = lib.getIdioma().toLowerCase().contains(textoPrest); break;
                                        case "*": 
                                            coincide = lib.getISBN().toLowerCase().contains(textoPrest) ||
                                                       lib.getTitulo().toLowerCase().contains(textoPrest) ||
                                                       lib.getAutor().toLowerCase().contains(textoPrest) ||
                                                       lib.getPais().toLowerCase().contains(textoPrest) ||
                                                       lib.getIdioma().toLowerCase().contains(textoPrest);
                                            break;
                                    }
                                    
                                    if (coincide) {
                                        String paisId = lib.getPais() + " (" + lib.getIdioma() + ")";
                                        System.out.println(i + " - " + lib.getTitulo() + " - " + lib.getAutor() + " - " + paisId + " - " + lib.getISBN() + " - " + lib.getAnio() + " - " + lib.getNoLibros() + " - " + lib.getNoPrestados() + " - " + lib.getNoListaEspera()); 
                                    }
                                }
                            }
                            
                            System.out.println("\n¿QUIERES SACAR ALGÚN LIBRO DE LA BIBLIOTECA (S/N) ? "); 
                            String confPrest = scr.nextLine();
                            if (confPrest.equals("s") || confPrest.equals("S")) {
                                System.out.println("INTRODUCE LA POSICIÓN DEL LIBRO A SOLICITAR SU PRÉSTAMO: "); 
                                int posPrestamo = Integer.parseInt(scr.nextLine());
                                
                                int resPrestamo = gestor.Prestar(posPrestamo); 
                                if (resPrestamo == 1) {
                                    System.out.println("*** EL PRÉSTAMO SE HA CONCEDIDO, RECOGE EL LIBRO EN EL MOSTRADOR. ***"); 
                                } else if (resPrestamo == 0) {
                                    System.out.println("*** NO HAY EJEMPLARES DISPONIBLES, HAS SIDO AÑADIDO A LA LISTA DE ESPERA. ***"); 
                                } else {
                                    System.out.println("ERROR: LA POSICIÓN INDICADA NO ES VÁLIDA."); 
                                }
                            }
                        } else {
                            System.out.println("LA BIBLIOTECA ESTÁ VACÍA.");
                        }
                        break;

                    case 4:
                        // 4. DEVOLUCIÓN DE LIBROS
                        System.out.println("INTRODUCE EL ISBN A BUSCAR: "); 
                        String isbnDev = scr.nextLine().toLowerCase();
                        
                        int totalLibrosDev = gestor.NLibros(-1); // MEZCLA DE TODOS LOS REPOSITORIOS 
                        
                        if (totalLibrosDev > 0) {
                            System.out.println("\nPOS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES"); 
                            
                            for (int i = 0; i < totalLibrosDev; i++) {
                                TLibro lib = gestor.Descargar(-1, -1, i); 
                                if (lib != null && lib.getISBN().toLowerCase().contains(isbnDev)) { 
                                    String paisId = lib.getPais() + " (" + lib.getIdioma() + ")";
                                    System.out.println(i + " - " + lib.getTitulo() + " - " + lib.getAutor() + " - " + paisId + " - " + lib.getISBN() + " - " + lib.getAnio() + " - " + lib.getNoLibros() + " - " + lib.getNoPrestados() + " - " + lib.getNoListaEspera()); 
                                }
                            }
                            
                            System.out.println("\n¿QUIERES DEVOLVER ALGÚN LIBRO DE LA BIBLIOTECA (S/N) ? "); 
                            String confDev = scr.nextLine();
                            if (confDev.equals("s") || confDev.equals("S")) {
                                System.out.println("INTRODUCE LA POSICIÓN DEL LIBRO A DEVOLVER: "); 
                                int posDevolucion = Integer.parseInt(scr.nextLine());
                                
                                int resDev = gestor.Devolver(posDevolucion); 
                                if (resDev == 1 || resDev == 0) {
                                    System.out.println("*** SE HA DEVUELTO CORRECTAMENTE EL LIBRO. ***");
                                } else if (resDev == 2) {
                                    System.out.println("ERROR: EL LIBRO NO SE PUEDE DEVOLVER PORQUE NO CONSTAN PRÉSTAMOS."); 
                                } else {
                                    System.out.println("ERROR: LA POSICIÓN INDICADA NO ES VÁLIDA."); 
                                }
                            }
                        } else {
                            System.out.println("LA BIBLIOTECA ESTÁ VACÍA.");
                        }
                        break;

                    case 0:
                        System.out.println("SALIENDO DEL GESTOR BIBLIOTECARIO..."); 
                        break;
                    default:
                        System.out.println("OPCIÓN INCORRECTA.");
                }
            } while (opc != 0);
        } catch (Exception e) {
            System.out.println("\nERROR DE CONEXIÓN\n");
        }
    }

    private static void Administracion(GestorBibliotecaIntf gestor, int ida) {
        int opc = 0;
        Scanner scr = new Scanner(System.in);

        do {
            System.out.println("\nGESTOR BIBLIOTECARIO 2.0 (M. ADMINISTRACION)");
            System.out.println("\n******************************************");
            System.out.println("\n1. CARGAR REPOSITORIO");
            System.out.println("\n2. GUARDAR REPOSITORIO");
            System.out.println("\n3. NUEVO LIBRO");
            System.out.println("\n4. COMPRAR LIBROS");
            System.out.println("\n5. RETIRAR LIBROS");
            System.out.println("\n6. ORDENAR LIBROS");
            System.out.println("\n7. BUSCAR LIBROS");
            System.out.println("\n8. LISTAR LIBROS");
            System.out.println("\n0.- SALIR");
            System.out.println("\nELIGE OPCIÓN: ");

            try {
                opc = Integer.parseInt(scr.nextLine()); 

                switch (opc) {
                    case 1:
                        // 1. CARGAR DATOS
                        System.out.println("INTRODUCE EL NOMBRE DEL FICHERO DE DATOS: "); 
                        String nombreFichero = scr.nextLine();

                        // LLAMADA RMI AL SERVIDOR
                        int resultadoCarga = gestor.AbrirRepositorio(ida, nombreFichero);

                        // GESTIÓN DE RESPUESTAS SEGÚN LA INTERFAZ
                        switch (resultadoCarga) {
                            case 1:
                                System.out.println("*** EL REPOSITORIO HA SIDO CARGADO. ***"); 
                                break;
                            case 0:
                                System.out.println("ERROR: NO SE HA PODIDO ABRIR EL FICHERO REPOSITORIO."); 
                                break;
                            case -1:
                                System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR O EL IDA NO COINCIDE."); 
                                break;
                            case -2:
                                System.out.println("ERROR: YA EXISTE UN REPOSITORIO CARGADO CON EL MISMO NOMBRE DE FICHERO."); 
                                break;
                            default:
                                System.out.println("ERROR DESCONOCIDO AL CARGAR EL REPOSITORIO.");
                        }
                        break;
                        
                    case 2:
                        // 2. GUARDAR REPOSITORIO
                        int numRepos = gestor.NRepositorios(ida); 
                        
                        if (numRepos <= 0) {
                            System.out.println("NO HAY REPOSITORIOS CARGADOS ACTUALMENTE.");
                        } else {
                            System.out.println("POS - NOMBRE - DIRECCION - Nº LIBROS"); 
                            System.out.println("** - ****** - ********* - *********"); 
                            
                            int totalLibros = 0;
                            
                            for (int i = 0; i < numRepos; i++) {
                                TDatosRepositorio datos = gestor.DatosRepositorio(ida, i); 
                                if (datos != null) {
                                    System.out.println((i + 1) + " - " + datos.getNombre() + " - " + datos.getDireccion() + " - " + datos.getNumLibros()); 
                                    totalLibros += datos.getNumLibros();
                                }
                            }
                            
                            System.out.println("0 - TODOS LOS REPOSITORIOS - " + totalLibros); 
                            System.out.println("ELIGE REPOSITORIO: "); 
                            int opcionGuardar = Integer.parseInt(scr.nextLine());
                            
                            int repoIndex = 0 ; 
                            if(opcionGuardar == 0)
                            {
                                repoIndex = -1 ; 
                            }
                            else
                            {
                                repoIndex = opcionGuardar - 1 ; 
                            }
                            
                            int resultadoGuardar = gestor.GuardarRepositorio(ida, repoIndex); 
                            
                            switch (resultadoGuardar) {
                                case 1:
                                    System.out.println("*** SE HA GUARDADO EL/LOS REPOSITORIOS SELECCIONADOS DE LA BIBLIOTECA. ***"); 
                                    break;
                                case 0:
                                    System.out.println("ERROR: NO SE HA PODIDO GUARDAR A FICHERO EL O LOS REPOSITORIOS."); 
                                    break;
                                case -1:
                                    System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR O EL IDA NO COINCIDE."); 
                                    break;
                                case -2:
                                    System.out.println("ERROR: EL REPOSITORIO NO EXISTE."); 
                                    break;
                                default:
                                    System.out.println("ERROR DESCONOCIDO AL GUARDAR EL REPOSITORIO.");
                            }
                        }
                        break;
                    
                    case 3:
                        // 3. NUEVO LIBRO
                        TLibro nuevoLibro = new TLibro();
                        System.out.println("INTRODUCE EL ISBN: "); 
                        nuevoLibro.setISBN(scr.nextLine());
                        System.out.println("INTRODUCE EL AUTOR: "); 
                        nuevoLibro.setAutor(scr.nextLine());
                        System.out.println("INTRODUCE EL TITULO: "); 
                        nuevoLibro.setTitulo(scr.nextLine());
                        System.out.println("INTRODUCE EL AÑO: "); 
                        nuevoLibro.setAnio(Integer.parseInt(scr.nextLine()));
                        System.out.println("INTRODUCE EL PAÍS: "); 
                        nuevoLibro.setPais(scr.nextLine());
                        System.out.println("INTRODUCE EL IDIOMA: "); 
                        nuevoLibro.setIdioma(scr.nextLine());
                        System.out.println("INTRODUCE NÚMERO DE LIBROS INICIAL: "); 
                        nuevoLibro.setNoLibros(Integer.parseInt(scr.nextLine()));
                        
                        nuevoLibro.setNoPrestados(0);
                        nuevoLibro.setNoListaEspera(0);

                        int nRepos = gestor.NRepositorios(ida);
                        
                        if (nRepos <= 0) {
                            System.out.println("NO HAY REPOSITORIOS CARGADOS PARA AÑADIR EL LIBRO.");
                        } else {
                            System.out.println("POS - NOMBRE - DIRECCION - Nº LIBROS"); 
                            for (int i = 0; i < nRepos; i++) {
                                TDatosRepositorio datos = gestor.DatosRepositorio(ida, i);
                                if (datos != null) {
                                    System.out.println((i + 1) + " - " + datos.getNombre() + " - " + datos.getDireccion() + " - " + datos.getNumLibros());
                                }
                            }
                            
                            System.out.println("ELIGE REPOSITORIO: "); 
                            int repoElegido = Integer.parseInt(scr.nextLine()) - 1; 

                            int resNuevo = gestor.NuevoLibro(ida, nuevoLibro, repoElegido); 
                            
                            switch (resNuevo) {
                                case 1:
                                    System.out.println("*** EL LIBRO HA SIDO AÑADIDO CORRECTAMENTE. ***"); 
                                    break;
                                case 0:
                                    System.out.println("ERROR: HAY UN LIBRO EN ALGÚN REPOSITORIO DE LA BIBLIOTECA QUE TIENE EL MISMO ISBN."); 
                                    break;
                                case -1:
                                    System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR O EL IDA NO COINCIDE."); 
                                    break;
                                case -2:
                                    System.out.println("ERROR: EL REPOSITORIO INDICADO NO EXISTE."); 
                                    break;
                                default:
                                    System.out.println("ERROR DESCONOCIDO AL AÑADIR EL LIBRO.");
                            }
                        }
                        break;

                    case 4:
                        // 4. COMPRAR LIBROS
                        System.out.println("INTRODUCE ISBN A BUSCAR: "); 
                        String isbnBuscar = scr.nextLine();

                        int posLibro = gestor.Buscar(ida, isbnBuscar);
                        
                        if (posLibro >= 0) {
                            TLibro libroEncontrado = gestor.Descargar(ida, -1, posLibro);
                            
                            if (libroEncontrado != null) {
                                System.out.println("POS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES");
                                String paisIdioma = libroEncontrado.getPais() + " (" + libroEncontrado.getIdioma() + ")";
                                System.out.println(posLibro + " - " + libroEncontrado.getTitulo() + " - " + libroEncontrado.getAutor() + " - " + paisIdioma + " - " + libroEncontrado.getISBN() + " - " + libroEncontrado.getAnio() + " - " + libroEncontrado.getNoLibros() + " - " + libroEncontrado.getNoPrestados() + " - " + libroEncontrado.getNoListaEspera());

                                System.out.println("¿ES ESTE EL LIBRO DEL QUE DESEA COMPRAR MÁS UNIDADES (S/N) ? "); 
                                String confirmacion = scr.nextLine();
                                
                                if (confirmacion.equals("s") || confirmacion.equals("S")) {
                                    System.out.println("INTRODUCE NÚMERO DE LIBROS COMPRADOS: "); 
                                    int cantComprar = Integer.parseInt(scr.nextLine());
                                    
                                    int resComprar = gestor.Comprar(ida, isbnBuscar, cantComprar);
                                    
                                    switch (resComprar) {
                                        case 1:
                                            System.out.println("*** SE HAN AÑADIDO EL NÚMERO DE LIBROS INDICADOS. ***"); 
                                            break;
                                        case 0:
                                            System.out.println("ERROR: NO SE HA ENCONTRADO NINGÚN LIBRO CON EL ISBN INDICADO POR PARÁMETRO."); 
                                            break;
                                        case -1:
                                            System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR."); 
                                            break;
                                    }
                                } else {
                                    System.out.println("OPERACIÓN DE COMPRA CANCELADA.");
                                }
                            } else {
                                System.out.println("ERROR AL DESCARGAR LOS DETALLES DEL LIBRO.");
                            }
                        } else if (posLibro == -2) {
                            System.out.println("NO SE HA ENCONTRADO NINGÚN LIBRO CON EL ISBN INDICADO."); 
                        } else {
                            System.out.println("ERROR DE ADMINISTRADOR AL REALIZAR LA BÚSQUEDA."); 
                        }
                        break;
                        
                    case 5:
                        // 5. RETIRAR LIBROS
                        System.out.println("INTRODUCE ISBN A BUSCAR: "); 
                        String isbnRetirar = scr.nextLine();

                        int posRetirar = gestor.Buscar(ida, isbnRetirar);
                        
                        if (posRetirar >= 0) {
                            TLibro libroRetirar = gestor.Descargar(ida, -1, posRetirar);
                            
                            if (libroRetirar != null) {
                                System.out.println("POS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES");
                                String paisIdioma = libroRetirar.getPais() + " (" + libroRetirar.getIdioma() + ")";
                                System.out.println(posRetirar + " - " + libroRetirar.getTitulo() + " - " + libroRetirar.getAutor() + " - " + paisIdioma + " - " + libroRetirar.getISBN() + " - " + libroRetirar.getAnio() + " - " + libroRetirar.getNoLibros() + " - " + libroRetirar.getNoPrestados() + " - " + libroRetirar.getNoListaEspera());

                                System.out.println("¿ES ESTE EL LIBRO DEL QUE DESEA RETIRAR UNIDADES (S/N) ? "); 
                                String confirmacion = scr.nextLine();
                                
                                if (confirmacion.equals("s") || confirmacion.equals("S")) {
                                    System.out.println("INTRODUCE NÚMERO DE UNIDADES A RETIRAR: "); 
                                    int cantRetirar = Integer.parseInt(scr.nextLine());
                                    
                                    int resRetirar = gestor.Retirar(ida, isbnRetirar, cantRetirar);
                                    
                                    switch (resRetirar) {
                                        case 1:
                                            System.out.println("*** SE HAN RETIRADO EL NÚMERO DE LIBROS INDICADOS. ***"); 
                                            break;
                                        case 2:
                                            System.out.println("ERROR: NO HAY SUFICIENTES EJEMPLARES DISPONIBLES PARA SER RETIRADOS."); 
                                            break;
                                        case 0:
                                            System.out.println("ERROR: NO SE HA ENCONTRADO NINGÚN LIBRO CON EL ISBN INDICADO."); 
                                            break;
                                        case -1:
                                            System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR."); 
                                            break;
                                    }
                                } else {
                                    System.out.println("OPERACIÓN CANCELADA.");
                                }
                            }
                        } else if (posRetirar == -2) {
                            System.out.println("NO SE HA ENCONTRADO NINGÚN LIBRO CON EL ISBN INDICADO."); 
                        } else {
                            System.out.println("ERROR DE ADMINISTRADOR AL REALIZAR LA BÚSQUEDA."); 
                        }
                        break;

                    case 6:
                        // 6. ORDENAR LIBROS
                        System.out.println("CÓDIGO DE ORDENACIÓN"); 
                        System.out.println("0. POR ISBN"); 
                        System.out.println("1. POR TÍTULO"); 
                        System.out.println("2. POR AUTOR"); 
                        System.out.println("3. POR AÑO"); 
                        System.out.println("4. POR PAIS"); 
                        System.out.println("5. POR IDIOMA"); 
                        System.out.println("6. POR Nº DE LIBROS DISPONIBLES"); 
                        System.out.println("7. POR Nº DE LIBROS PRESTADOS"); 
                        System.out.println("8. POR Nº DE LIBROS EN ESPERA"); 
                        System.out.println("INTRODUCE CÓDIGO: "); 
                        
                        int codigoOrden = Integer.parseInt(scr.nextLine());
                        boolean ordenado = gestor.Ordenar(ida, codigoOrden);
                        
                        if (ordenado) {
                            System.out.println("*** LA BIBLIOTECA HA SIDO ORDENADA CORRECTAMENTE. ***"); 
                        } else {
                            System.out.println("ERROR: NO HAY UN USUARIO IDENTIFICADO COMO ADMINISTRADOR."); 
                        }
                        break;

                    case 7:
                        // 7. BUSCAR LIBROS POR CONTENIDO
                        System.out.println("INTRODUCE EL TEXTO A BUSCAR: "); 
                        String textoBuscado = scr.nextLine().toLowerCase(); 
                        
                        System.out.println("CÓDIGO DE BÚSQUEDA"); 
                        System.out.println("I. POR ISBN"); 
                        System.out.println("T. POR TÍTULO"); 
                        System.out.println("A. POR AUTOR"); 
                        System.out.println("P. POR PAÍS"); 
                        System.out.println("D. POR IDIOMA"); 
                        System.out.println("*.- POR TODOS LOS CAMPOS."); 
                        System.out.println("INTRODUCE CÓDIGO: "); 
                        String codigoBusqueda = scr.nextLine().toUpperCase();
                        
                        // LISTAR REPOSITORIOS PARA ELEGIR
                        int numRep = gestor.NRepositorios(ida);
                        System.out.println("POS - NOMBRE - DIRECCION - Nº LIBROS");
                        int totalLibr = 0;
                        for (int i = 0; i < numRep; i++) {
                            TDatosRepositorio d = gestor.DatosRepositorio(ida, i);
                            if (d != null) {
                                System.out.println((i + 1) + " - " + d.getNombre() + " - " + d.getDireccion() + " - " + d.getNumLibros());
                                totalLibr += d.getNumLibros();
                            }
                        }
                        System.out.println("0 - TODOS LOS REPOSITORIOS - " + totalLibr);
                        
                        System.out.println("ELIGE REPOSITORIO: "); 
                        int opcionRep = Integer.parseInt(scr.nextLine());
                        
                        int indexRep = 0 ; 
                        if(opcionRep == 0)
                        {
                            indexRep = -1 ; 
                        }
                        else
                        {
                            indexRep = opcionRep -1 ; 
                        }
                        
                        int librosTotalesEnRepo = gestor.NLibros(indexRep); 
                        
                        if (librosTotalesEnRepo > 0) {
                            System.out.println("\nPOS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES"); 
                            
                            for (int i = 0; i < librosTotalesEnRepo; i++) {
                                TLibro lib = gestor.Descargar(ida, indexRep, i);
                                if (lib != null) {
                                    boolean coincide = false;
                                    
                                    switch (codigoBusqueda) {
                                        case "I": coincide = lib.getISBN().toLowerCase().contains(textoBuscado); break;
                                        case "T": coincide = lib.getTitulo().toLowerCase().contains(textoBuscado); break;
                                        case "A": coincide = lib.getAutor().toLowerCase().contains(textoBuscado); break;
                                        case "P": coincide = lib.getPais().toLowerCase().contains(textoBuscado); break;
                                        case "D": coincide = lib.getIdioma().toLowerCase().contains(textoBuscado); break;
                                        case "*": 
                                            coincide = lib.getISBN().toLowerCase().contains(textoBuscado) ||
                                                       lib.getTitulo().toLowerCase().contains(textoBuscado) ||
                                                       lib.getAutor().toLowerCase().contains(textoBuscado) ||
                                                       lib.getPais().toLowerCase().contains(textoBuscado) ||
                                                       lib.getIdioma().toLowerCase().contains(textoBuscado);
                                            break;
                                    }
                                    
                                    if (coincide) {
                                        String paisId = lib.getPais() + " (" + lib.getIdioma() + ")";
                                        System.out.println(i + " - " + lib.getTitulo() + " - " + lib.getAutor() + " - " + paisId + " - " + lib.getISBN() + " - " + lib.getAnio() + " - " + lib.getNoLibros() + " - " + lib.getNoPrestados() + " - " + lib.getNoListaEspera());
                                    }
                                }
                            }
                        }
                        System.out.println("PULSA LA TECLA RETURN PARA CONTINUAR....."); 
                        scr.nextLine();
                        break;

                    case 8:
                        // 8. LISTAR LIBROS
                        int totalLista = gestor.NLibros(-1); 
                        
                        if (totalLista > 0) {
                            System.out.println("\nPOS - TITULO - AUTOR - PAIS (IDIOMA) - ISBN - AÑO - DIS - PRE - RES"); 
                            
                            for (int i = 0; i < totalLista; i++) {
                                TLibro libLista = gestor.Descargar(ida, -1, i); 
                                if (libLista != null) {
                                    String paisId = libLista.getPais() + " (" + libLista.getIdioma() + ")";
                                    System.out.println(i + " - " + libLista.getTitulo() + " - " + libLista.getAutor() + " - " + paisId + " - " + libLista.getISBN() + " - " + libLista.getAnio() + " - " + libLista.getNoLibros() + " - " + libLista.getNoPrestados() + " - " + libLista.getNoListaEspera());
                                }
                            }
                        } else {
                            System.out.println("LA BIBLIOTECA ESTÁ VACÍA.");
                        }
                        break;
                    case 0:
                        System.out.println("SALIENDO DEL MENÚ DE ADMINISTRACIÓN...");
                        break;
                    default:
                        System.out.println("OPCIÓN INCORRECTA.");
                }
            } catch (Exception e) {
                System.out.println("\nERROR : " + e.getMessage() + "\n");
            }
        } while (opc != 0);
    }
}
