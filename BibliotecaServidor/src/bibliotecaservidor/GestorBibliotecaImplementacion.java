package bibliotecaservidor;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import bibliotecacomun.GestorBibliotecaIntf;
import bibliotecacomun.TLibro;
import bibliotecacomun.TDatosRepositorio;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.text.Collator;
import java.util.Locale;

public class GestorBibliotecaImplementacion extends UnicastRemoteObject implements GestorBibliotecaIntf {

    
    private static int idAdmin = -1;
    private static int campoOrdenacion = 0;
    private static List<Repositorio> repositorios = new ArrayList<>();
    private String PATH ; 
    
    public GestorBibliotecaImplementacion() throws RemoteException {
        super();
    }

    @Override
    public int Conexion(String Passwd) throws RemoteException {
        // COMPROBAMOS SI YA HAY UN ADMINISTRADOR CONECTADO
        if (idAdmin != -1) {
            return -1;
        } else {
            if (Passwd.equals("563498") == false) {
                return -2;
            } else {
                // GENERAMOS UN ID ALEATORIO Y LO GUARDAMOS
                idAdmin = (int) (1 + Math.random() * 1000000);
                return idAdmin;
            }
        }
    }

    @Override
    public boolean Desconexion(int Ida) throws RemoteException {
        // COMPROBAMOS QUE EL IDA RECIBIDO SEA EL DEL ADMIN ACTUAL
        if (Ida == idAdmin) {
            idAdmin = -1;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int AbrirRepositorio(int Ida, String NomFichero) throws RemoteException {
        if (Ida == idAdmin && idAdmin != -1) {
            boolean encontrado = false;
            int i = 0;
            // BUSCAMOS SI EL FICHERO YA ESTÁ CARGADO 
            while (encontrado == false && i < repositorios.size()) {
                
                if (repositorios.get(i).getNomFichero().equals(NomFichero)) {
                    encontrado = true;
                }
                i++;
            }

            // SI YA ESTABA CARGADO, DEVOLVEMOS -2
            if (encontrado == true) {
                return -2;
            } else {
                try {
                    
                    // CREAMOS UN OBJETO FILE PARA SABER LA RUTA
                    File archivo = new File(NomFichero);
                    
                    String Path = new File (".").getCanonicalPath() ; 
                    
                    // CHIVATO: IMPRIMIMOS LA RUTA EXACTA DONDE JAVA ESTÁ BUSCANDO
                    System.out.println("INTENTANDO ABRIR EL ARCHIVO EN: " + Path);
                    
                    // ABRIMOS EL FICHERO PARA LEER DATOS BINARIOS
                    RandomAccessFile fichero = new RandomAccessFile(Path + "/" + NomFichero, "r"); 
                    //DataInputStream fichero = new DataInputStream(new FileInputStream(Path + "/" + NomFichero));

                    // LEEMOS LA CABECERA DEL FICHERO
                    int numLibros = fichero.readInt();
                    String NomRepo = fichero.readUTF();
                    String DirRepo = fichero.readUTF();
                    List<TLibro> lista_libros = new ArrayList<>();

                    // RECORREMOS TODOS LOS LIBROS QUE INDICA LA CABECERA 
                    for (int j = 0; j < numLibros; j++) {
                        TLibro libro = new TLibro();
                        libro.setISBN(fichero.readUTF());
                        libro.setTitulo(fichero.readUTF());
                        libro.setAutor(fichero.readUTF());
                        libro.setAnio(fichero.readInt());
                        libro.setPais(fichero.readUTF());
                        libro.setIdioma(fichero.readUTF());
                        libro.setNoLibros(fichero.readInt());
                        libro.setNoPrestados(fichero.readInt());
                        libro.setNoListaEspera(fichero.readInt());

                        lista_libros.add(libro);
                    }

                    // CERRAMOS EL FLUJO DE DATOS
                    fichero.close();

                    // CREAMOS EL REPOSITORIO Y LO AÑADIMOS A LA LISTA
                    Repositorio repositorio_nuevo = new Repositorio(NomFichero, NomRepo, DirRepo, lista_libros);
                    repositorios.add(repositorio_nuevo);

                    // ORDENAMOS EL NUEVO REPOSITORIO
                    ordenarRepositorio(repositorio_nuevo, this.campoOrdenacion);

                    return 1;
                } catch (Exception e) {
                    return 0; // ERROR AL LEER EL FICHERO
                }
            }//563498
        } else {
            return -1; // ERROR DE SEGURIDAD
        }
    }

    @Override
    public int GuardarRepositorio(int Ida, int Repo) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return -1;
        } else {
            if (Repo == -1) {
                try {
                    // GUARDAMOS TODOS LOS REPOSITORIOS 
                    for (int i = 0; i < repositorios.size(); i++) {
                        guardarUnFichero(repositorios.get(i));
                    }
                    return 1;
                } catch (Exception e) {
                    return 0;
                }
            } else {
                // COMPROBAMOS QUE EL ÍNDICE DEL REPOSITORIO SEA VÁLIDO
                if (Repo >= repositorios.size() || Repo < 0) {
                    return -2;
                } else {
                    try {
                        // GUARDAMOS SOLO EL REPOSITORIO INDICADO
                        guardarUnFichero(repositorios.get(Repo));
                        return 1;
                    } catch (Exception e) {
                        return 0;
                    }
                }
            }
        }
    }

    // MÉTODO AUXILIAR PARA GUARDAR UN SOLO REPOSITORIO A FICHERO
    private void guardarUnFichero(Repositorio repo_leido) throws Exception {
        
        // OBTENEMOS LA RUTA ABSOLUTA 
        String rutaBase = new File(".").getCanonicalPath();
        File archivoDato = new File(rutaBase, repo_leido.getNomFichero());
        
        // ABRIMOS EL ARCHIVO EN MODO "rw" (LECTURA Y ESCRITURA)
        RandomAccessFile fichero = new RandomAccessFile(archivoDato, "rw");
        
        // Vaciamos el archivo por si antes era más grande y ahora tiene menos libros
        fichero.setLength(0);

        // ESCRIBIMOS LA CABECERA
        fichero.writeInt(repo_leido.getLibros().size());
        fichero.writeUTF(repo_leido.getNomRepositorio());
        fichero.writeUTF(repo_leido.getDireccion());

        List<TLibro> libros_obtenidos = repo_leido.getLibros();
        // RECORREMOS Y GUARDAMOS TODOS LOS LIBROS 
        for (int j = 0; j < libros_obtenidos.size(); j++) {
            fichero.writeUTF(libros_obtenidos.get(j).getISBN());
            fichero.writeUTF(libros_obtenidos.get(j).getTitulo());
            fichero.writeUTF(libros_obtenidos.get(j).getAutor());
            fichero.writeInt(libros_obtenidos.get(j).getAnio());
            fichero.writeUTF(libros_obtenidos.get(j).getPais());
            fichero.writeUTF(libros_obtenidos.get(j).getIdioma());
            fichero.writeInt(libros_obtenidos.get(j).getNoLibros());
            fichero.writeInt(libros_obtenidos.get(j).getNoPrestados());
            fichero.writeInt(libros_obtenidos.get(j).getNoListaEspera());
        }
        fichero.close();
    }

    @Override
    public int NRepositorios(int Ida) throws RemoteException {
        if (idAdmin != -1 && idAdmin != Ida) {
            return -1;
        } else {
            return repositorios.size();
        }
    }

    @Override
    public TDatosRepositorio DatosRepositorio(int Ida, int Repo) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return null;
        } else {
            // SI EL ÍNDICE NO ES VÁLIDO DEVOLVEMOS DATOS VACÍOS
            if (Repo >= repositorios.size() || Repo < 0) {
                return new TDatosRepositorio("???", "", 0);
            } else {
                Repositorio r = repositorios.get(Repo);
                return new TDatosRepositorio(r.getNomRepositorio(), r.getDireccion(), r.getLibros().size());
            }
        }
    }

    @Override
    public int NuevoLibro(int Ida, TLibro libro, int Repo) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return -1;
        } else {
            if (Repo >= repositorios.size() || Repo < 0) {
                return -2;
            } else {
                // BUSCAMOS SI EL LIBRO YA EXISTE EN ALGÚN SITIO
                if (buscarIndicesLibro(libro.getISBN()) != null) {
                    return 0; // YA EXISTE EN ALGÚN REPOSITORIO
                } else {
                    // AÑADIMOS Y ORDENAMOS
                    repositorios.get(Repo).getLibros().add(libro);
                    ordenarRepositorio(repositorios.get(Repo), this.campoOrdenacion);
                    return 1;
                }
            }
        }
    }

    @Override
    public int Comprar(int Ida, String Isbn, int NoLibros) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return -1;
        }

        // BUSCAMOS EL LIBRO POR ISBN
        int[] indices = buscarIndicesLibro(Isbn);
        if (indices == null) {
            return 0; // NO ENCONTRADO
        }

        Repositorio repo_modificado = repositorios.get(indices[0]);
        TLibro libro_obtenido = repo_modificado.getLibros().get(indices[1]);

        // SUMAMOS LOS EJEMPLARES COMPRADOS 
        libro_obtenido.setNoLibros(libro_obtenido.getNoLibros() + NoLibros);

        // SI HAY USUARIOS ESPERANDO --> ACTUALIZAMOS LISTA DE ESPERA ...
        while (libro_obtenido.getNoListaEspera() > 0 && libro_obtenido.getNoLibros() > 0) {
            libro_obtenido.setNoListaEspera(libro_obtenido.getNoListaEspera() - 1);
            libro_obtenido.setNoLibros(libro_obtenido.getNoLibros() - 1);
            libro_obtenido.setNoPrestados(libro_obtenido.getNoPrestados() + 1);
        }

        // ORDENAMOS DE NUEVO
        ordenarRepositorio(repo_modificado, this.campoOrdenacion);
        return 1;
    }

    @Override
    public int Retirar(int Ida, String Isbn, int NoLibros) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return -1;
        }

        // BUSCAMOS EL LIBRO POR ISBN
        int[] indices = buscarIndicesLibro(Isbn);
        if (indices == null) {
            return 0; // NO ENCONTRADO
        }

        Repositorio repo_modificado = repositorios.get(indices[0]);
        TLibro libro_obtenido = repo_modificado.getLibros().get(indices[1]);

        // COMPROBAMOS SI HAY SUFICIENTES LIBROS PARA RETIRAR
        if (libro_obtenido.getNoLibros() < NoLibros) {
            return 2;
        } else {
            libro_obtenido.setNoLibros(libro_obtenido.getNoLibros() - NoLibros);
            ordenarRepositorio(repo_modificado, this.campoOrdenacion);
            return 1;
        }
    }

    // MÉTODO AUXILIAR PARA BUSCAR ÍNDICES DE UN LIBRO --> DEVUELVE POS DE REPOSITORIO Y POS EN LA LISTA
    private int[] buscarIndicesLibro(String isbn) {
        for (int i = 0; i < repositorios.size(); i++) {
            List<TLibro> libros_leidos = repositorios.get(i).getLibros();
            for (int j = 0; j < libros_leidos.size(); j++) {
                if (libros_leidos.get(j).getISBN().equals(isbn)) {
                    // DEVOLVEMOS UN ARRAY CON EL ÍNDICE DEL REPOSITORIO Y EL ÍNDICE DEL LIBRO
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    @Override
    public boolean Ordenar(int Ida, int Campo) throws RemoteException {
        // COMPROBAMOS SEGURIDAD
        if (idAdmin == -1 || idAdmin != Ida) {
            return false;
        } else {
            // CAMBIAMOS EL CRITERIO GLOBAL Y ORDENAMOS TODOS LOS REPOSITORIOS 
            this.campoOrdenacion = Campo;
            for (int i = 0; i < repositorios.size(); i++) {
                ordenarRepositorio(repositorios.get(i), Campo);
            }
            return true;
        }
    }

    @Override
    public int NLibros(int Repo) throws RemoteException {
        if (Repo == -1) {
            // SUMAMOS LOS LIBROS DE TODOS LOS REPOSITORIOS 
            int suma = 0;
            for (int i = 0; i < repositorios.size(); i++) {
                suma = suma + repositorios.get(i).getLibros().size();
            }
            return suma;
        } else {
            if (Repo >= repositorios.size() || Repo < 0) {
                return -1;
            } else {
                // DEVOLVEMOS LOS LIBROS DEL REPOSITORIO INDICADO
                return repositorios.get(Repo).getLibros().size();
            }
        }
    }

    @Override
    public int Buscar(int Ida, String Isbn) throws RemoteException {
        if (idAdmin == -1 || idAdmin != Ida) {
            return -1;
        } else {
            List<TLibro> mezcla = new ArrayList<>();
            // AÑADIMOS TODOS LOS LIBROS A UNA LISTA MEZCLADA 
            for (int i = 0; i < repositorios.size(); i++) {
                mezcla.addAll(repositorios.get(i).getLibros());
            }

            // ORDENAMOS LA LISTA MEZCLADA
            ordenarLista(mezcla, this.campoOrdenacion);

            // BUSCAMOS LA POSICIÓN 
            for (int i = 0; i < mezcla.size(); i++) {
                if (mezcla.get(i).getISBN().equals(Isbn)) {
                    return i;
                }
            }
            return -2;
        }
    }

    @Override
    public TLibro Descargar(int Ida, int Repo, int Pos) throws RemoteException {
        List<TLibro> listaObjetivo;

        if (Repo == -1) {
            listaObjetivo = new ArrayList<>();
            // MEZCLAMOS TODOS LOS REPOSITORIOS
            for (int i = 0; i < repositorios.size(); i++) {
                Repositorio r = repositorios.get(i);
                listaObjetivo.addAll(r.getLibros());
            }
            ordenarLista(listaObjetivo, this.campoOrdenacion);
        } else {
            if (Repo < 0 || Repo >= repositorios.size()) {
                return null;
            }
            listaObjetivo = repositorios.get(Repo).getLibros();
        }

        if (Pos < 0 || Pos >= listaObjetivo.size()) {
            return null;
        }

        TLibro libroOriginal = listaObjetivo.get(Pos);

        // CREAMOS COPIA 
        TLibro libroDevuelto = new TLibro();
        libroDevuelto.setISBN(libroOriginal.getISBN());
        libroDevuelto.setTitulo(libroOriginal.getTitulo());
        libroDevuelto.setAutor(libroOriginal.getAutor());
        libroDevuelto.setAnio(libroOriginal.getAnio());
        libroDevuelto.setPais(libroOriginal.getPais());
        libroDevuelto.setNoLibros(libroOriginal.getNoLibros());
        libroDevuelto.setIdioma(libroOriginal.getIdioma());

        // APLICAMOS FILTRO DE SEGURIDAD 
        if (this.idAdmin != -1 && this.idAdmin == Ida) {
            libroDevuelto.setNoPrestados(libroOriginal.getNoPrestados());
            libroDevuelto.setNoListaEspera(libroOriginal.getNoListaEspera());
        } else {
            libroDevuelto.setNoPrestados(0);
            libroDevuelto.setNoListaEspera(0);
        }

        return libroDevuelto;
    }

    @Override
    public int Prestar(int Pos) throws RemoteException {
        List<TLibro> mezcla = new ArrayList<>();
        // CREAMOS LA MEZCLA USANDO 
        for (int i = 0; i < repositorios.size(); i++) {
            Repositorio r = repositorios.get(i);
            mezcla.addAll(r.getLibros());
        }

        ordenarLista(mezcla, this.campoOrdenacion);

        if (Pos < 0 || Pos >= mezcla.size()) {
            return -1;
        }

        TLibro libroAPrestar = mezcla.get(Pos);
        int resultado;

        // VERIFICAMOS SI HAY STOCK PARA PRESTAR O VA A LA LISTA DE ESPERA
        if (libroAPrestar.getNoLibros() > 0) {
            libroAPrestar.setNoLibros(libroAPrestar.getNoLibros() - 1);
            libroAPrestar.setNoPrestados(libroAPrestar.getNoPrestados() + 1);
            resultado = 1;
        } else {
            libroAPrestar.setNoListaEspera(libroAPrestar.getNoListaEspera() + 1);
            resultado = 0;
        }

        // BUSCAMOS SU REPOSITORIO DE ORIGEN Y LO ORDENAMOS 
        /*
        for(int i = 0; i < repositorios.size(); i++)
        {
            Repositorio r = repositorios.get(i) ; 
            
            List<TLibro> libros_obtenidos = r.getLibros() ; 
            boolean encontrado = false ; 
            int j = 0 ; 
            
            while(j < libros_obtenidos.size() && encontrado == false)
            {
                if (libroAPrestar.equals(libros_obtenidos.get(j)))
                {
                    encontrado = true ; 
                    ordenarLista(libros_obtenidos, campoOrdenacion);
                }
                j++ ; 
            }
        }
        */
        
        //metodo anterior mejorado
        for (int i = 0; i < repositorios.size(); i++) {
            Repositorio r = repositorios.get(i);
            if (r.getLibros().contains(libroAPrestar)) {
                ordenarLista(r.getLibros(), campoOrdenacion);
                break;
            }
        }
        
        return resultado;
    }

    @Override
    public int Devolver(int Pos) throws RemoteException {
        List<TLibro> mezcla = new ArrayList<>();
        // CREAMOS LA MEZCLA USANDO 
        for (int i = 0; i < repositorios.size(); i++) {
            Repositorio r = repositorios.get(i);
            mezcla.addAll(r.getLibros());
        }

        ordenarLista(mezcla, this.campoOrdenacion);

        if (Pos < 0 || Pos >= mezcla.size()) {
            return -1;
        }

        TLibro libroADevolver = mezcla.get(Pos);
        int resultado;

        // ASIGNAMOS A LISTA DE ESPERA O ACTUALIZAMOS STOCK
        if (libroADevolver.getNoListaEspera() > 0) {
            libroADevolver.setNoListaEspera(libroADevolver.getNoListaEspera() - 1);
            resultado = 0;
        } else if (libroADevolver.getNoPrestados() > 0) {
            libroADevolver.setNoPrestados(libroADevolver.getNoPrestados() - 1);
            libroADevolver.setNoLibros(libroADevolver.getNoLibros() + 1);
            resultado = 1;
        } else {
            return 2;
        }

        // BUSCAMOS SU REPOSITORIO DE ORIGEN Y LO ORDENAMOS 
        for (int i = 0; i < repositorios.size(); i++) {
            Repositorio r = repositorios.get(i);
            if (r.getLibros().contains(libroADevolver)) {
                ordenarLista(r.getLibros(), this.campoOrdenacion);
                break;
            }
        }

        return resultado;
    }

    // MÉTODO AUXILIAR 
    private void ordenarRepositorio(Repositorio repo, int campo) {
        ordenarLista(repo.getLibros(), campo);
    }

    // MÉTODO AUXILIAR PARA COMPROBAR QUÉ LIBRO ES MAYOR 
    /*
    private boolean esMayor(TLibro l1, TLibro l2, int campo) {
        switch (campo) {
            case 0:
                return l1.getISBN().compareTo(l2.getISBN()) > 0;
            case 1:
                return l1.getTitulo().compareToIgnoreCase(l2.getTitulo()) > 0;
            case 2:
                return l1.getAutor().compareToIgnoreCase(l2.getAutor()) > 0;
            case 3:
                return l1.getAnio() > l2.getAnio();
            case 4:
                return l1.getPais().compareToIgnoreCase(l2.getPais()) > 0;
            case 5:
                return l1.getIdioma().compareToIgnoreCase(l2.getIdioma()) > 0;
            case 6:
                return l1.getNoLibros() > l2.getNoLibros();
            case 7:
                return l1.getNoPrestados() > l2.getNoPrestados();
            case 8:
                return l1.getNoListaEspera() > l2.getNoListaEspera();
            default:
                return false;
        }
    }
    */
    
    // MÉTODO AUXILIAR MEJORADO PARA COMPROBAR QUÉ LIBRO ES MAYOR 
    private boolean esMayor(TLibro l1, TLibro l2, int campo) {
        // CREAMOS UN COMPARADOR EN ESPAÑOL QUE ENTIENDE NUESTRO ALFABETO
        Collator comparador = Collator.getInstance(new Locale("es", "ES"));
        // LE DECIMOS QUE IGNORE TILDES Y MAYÚSCULAS
        comparador.setStrength(Collator.PRIMARY);

        switch (campo) {
            case 0:
                // EL ISBN SON NÚMEROS Y GUIONES, EL COMPARE TO NORMAL VALE
                return l1.getISBN().compareTo(l2.getISBN()) > 0;
            case 1:
                // USAMOS EL COMPARADOR PARA LOS TEXTOS QUE PUEDAN TENER TILDES
                return comparador.compare(l1.getTitulo(), l2.getTitulo()) > 0;
            case 2:
                return comparador.compare(l1.getAutor(), l2.getAutor()) > 0;
            case 3:
                return l1.getAnio() > l2.getAnio();
            case 4:
                return comparador.compare(l1.getPais(), l2.getPais()) > 0;
            case 5:
                return comparador.compare(l1.getIdioma(), l2.getIdioma()) > 0;
            case 6:
                return l1.getNoLibros() > l2.getNoLibros();
            case 7:
                return l1.getNoPrestados() > l2.getNoPrestados();
            case 8:
                return l1.getNoListaEspera() > l2.getNoListaEspera();
            default:
                return false;
        }
    }

    // MÉTODO ALGORITMO BURBUJA PARA ORDENAR LISTAS
    private void ordenarLista(List<TLibro> libros, int campo) {
        int n = libros.size();
        boolean intercambiado;
        for (int i = 0; i < n - 1; i++) {
            intercambiado = false;
            for (int j = 0; j < n - i - 1; j++) {
                TLibro l1 = libros.get(j);
                TLibro l2 = libros.get(j + 1);

                // REALIZAMOS INTERCAMBIO SI CORRESPONDE
                if (esMayor(l1, l2, campo)) {
                    libros.set(j, l2);
                    libros.set(j + 1, l1);
                    intercambiado = true;
                }
            }
            // ROMPEMOS EL BUCLE SI LA LISTA YA ESTÁ ORDENADA
            if (!intercambiado) {
                break;
            }
        }
    }
}
