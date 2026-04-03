/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bibliotecacomun;

import java.io.Serializable;

/**
 *
 * @author ivan
 */
public class TLibro implements Serializable{
    private String ISBN ; 
    private String Titulo ; 
    private String Autor ; 
    private int Anio ; 
    private String Pais ; 
    private int NoLibros ; 
    private int NoPrestados ; 
    private int NoListaEspera ; 
    private String idioma ; 

    public TLibro() {
    }

    public String getISBN() {
        return ISBN;
    }

    public void setISBN(String ISBN) {
        this.ISBN = ISBN;
    }

    public String getTitulo() {
        return Titulo;
    }

    public void setTitulo(String Titulo) {
        this.Titulo = Titulo;
    }

    public String getAutor() {
        return Autor;
    }

    public void setAutor(String Autor) {
        this.Autor = Autor;
    }

    public int getAnio() {
        return Anio;
    }

    public void setAnio(int Anio) {
        this.Anio = Anio;
    }

    public String getPais() {
        return Pais;
    }

    public void setPais(String Pais) {
        this.Pais = Pais;
    }

    public int getNoLibros() {
        return NoLibros;
    }

    public void setNoLibros(int NoLibros) {
        this.NoLibros = NoLibros;
    }

    public int getNoPrestados() {
        return NoPrestados;
    }

    public void setNoPrestados(int NoPrestados) {
        this.NoPrestados = NoPrestados;
    }

    public int getNoListaEspera() {
        return NoListaEspera;
    }

    public void setNoListaEspera(int NoListaEspera) {
        this.NoListaEspera = NoListaEspera;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }
}
