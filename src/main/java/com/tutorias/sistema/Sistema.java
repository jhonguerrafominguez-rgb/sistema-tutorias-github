
package com.tutorias.sistema;

import java.util.List;

public class Sistema {
    
    private BaseDatos bd= new BaseDatos();
    
    public void agregarInforme(Informe informe)
    {
        bd.agregarInforme(informe);
    }
    
    public void cambiarEstado(int idInforme, String nuevoEstado)
    {
        bd.cambiarEstado(idInforme, nuevoEstado);
    }
    
    public List<Informe> listarPorUsuario(int id_usuario)
    {
        return bd.listarPorUsuario(id_usuario);
    }
    
    public List<Informe> listarPendientes()
    {
        return bd.listarPendientes();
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

    public List<Informe> listarInformesPorTutor(int tutorId) {
        return bd.listarInformesPorTutor(tutorId);
    }
}
