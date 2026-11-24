
package com.tutorias.sistema;

import java.util.List;

public class Sistema {
    
    private BaseDatos bd= new BaseDatos();
    
    public void agregarInforme(Informe informe)
    {
        bd.agregarInforme(informe);
    }
    
    public List<Informe> listarPorUsuario(int id_usuario)
    {
        return bd.listarPorUsuario(id_usuario);
    }
    
    public Informe buscarInformePorId(int idInforme)
    {
        return bd.buscarInformePorId(idInforme);
    }
    
    public void actualizarEstado(int idInforme, String nuevoEstado, String motivoRechazo) {
        bd.actualizarEstado(idInforme, nuevoEstado, motivoRechazo);
    }
    
    public Usuario buscarPorEmailYPassword(String email, String password) {
        return bd.buscarPorEmailYPassword(email, password);
    }
    
    public void actualizarInforme(Informe informe) {
        bd.actualizarInforme(informe);
    }
    
    public void eliminarInforme(int id) {
        bd.eliminarInforme(id);
    }
    
    public List<Usuario> listarTutores() {
        return bd.listarTutores();
    }
    
    // ========== TAREAS ==========

    public void crearTarea(Tarea tarea) {
        bd.crearTarea(tarea);
    }

    public List<Tarea> listarTareas() {
        return bd.listarTareas();
    }
    
    public List<Tarea> listarTareasActivas() {
        return bd.listarTareasActivas();
    }

    public Tarea buscarTareaPorId(int id) {
        return bd.buscarTareaPorId(id);
    }

    public void actualizarTarea(Tarea tarea) {
        bd.actualizarTarea(tarea);
    }

    public void eliminarTarea(int id) {
        bd.eliminarTarea(id);
    }
    
    // ========== FORMATOS ==========

    public void agregarFormato(Formato formato) {
        bd.agregarFormato(formato);
    }

    public List<Formato> listarFormatos() {
        return bd.listarFormatos();
    }

    public void eliminarFormato(int id) {
        bd.eliminarFormato(id);
    }
    
    public boolean cambiarPassword(String vieja, String nueva, int id)
    {
        return bd.cambiarPassword(vieja, nueva, id);
    }
}
