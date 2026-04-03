/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bibliotecaservidor;
import bibliotecacomun.TLibro ; 
import java.util.List;

/**
 *
 * @author ivan
 */
class Repositorio {
    private String NomFichero ; 
    private String NomRepositorio ; 
    private String Direccion ; 
    private List<TLibro> libros ; 

    public Repositorio(String NomFichero, String NomRepositorio, String Direccion, List<TLibro> libros) {
        this.NomFichero = NomFichero;
        this.NomRepositorio = NomRepositorio;
        this.Direccion = Direccion;
        this.libros = libros;
    }


    public String getNomFichero() {
        return NomFichero;
    }

    public void setNomFichero(String NomFichero) {
        this.NomFichero = NomFichero;
    }

    public String getNomRepositorio() {
        return NomRepositorio;
    }

    public void setNomRepositorio(String NomRepositorio) {
        this.NomRepositorio = NomRepositorio;
    }

    public String getDireccion() {
        return Direccion;
    }

    public void setDireccion(String Direccion) {
        this.Direccion = Direccion;
    }

    public List<TLibro> getLibros() {
        return libros;
    }

    public void setLibros(List<TLibro> libros) {
        this.libros = libros;
    }
    
    
}
