
package com.tutorias.sistema;

import java.time.LocalDate;

public class Informe {
    
    private int id;
    private String nombre_tutor;
    private String titulo;
    private LocalDate fecha = LocalDate.now();
    private String estado;
    private String archivo;
    private int usuario_id;
    private String motivoRechazo;
    

    public Informe() {
    }

    public Informe(int id, String nombre_tutor, String titulo, LocalDate fecha, String estado, String archivo, int usuario_id) {
        this.id = id;
        this.nombre_tutor=nombre_tutor;
        this.titulo = titulo;
        this.fecha = fecha;
        this.estado = estado;
        this.archivo = archivo;
        this.usuario_id = usuario_id;
    }

    public Informe(String titulo, LocalDate fecha, String estado, String archivo, int usuario_id) {
        this.titulo = titulo;
        this.fecha = fecha;
        this.estado = estado;
        this.archivo = archivo;
        this.usuario_id = usuario_id;
    }
    
    
    
    public String mostrarInforme()
    {
        return "id: "+id+" | titulo: "+titulo+" | fecha: "+fecha+" | estado: "+estado+" | archivo: "+archivo+" | id_usuario: "+usuario_id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getArchivo() {
        return archivo;
    }

    public void setArchivo(String archivo) {
        this.archivo = archivo;
    }

    public int getUsuario_id() {
        return usuario_id;
    }

    public void setUsuario_id(int usuario_id) {
        this.usuario_id = usuario_id;
    }

    public String getNombre_tutor() {
        return nombre_tutor;
    }

    public void setNombre_tutor(String nombre_tutor) {
        this.nombre_tutor = nombre_tutor;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }
    
}
