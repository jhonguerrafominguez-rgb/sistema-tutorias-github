
package com.tutorias.sistema;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import java.util.Properties;

public class BaseDatos {
    
    private String url;
    private String user;
    private String password;
    
    public BaseDatos() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            this.url = prop.getProperty("DB_URL");
            this.user = prop.getProperty("DB_USER");
            this.password = prop.getProperty("DB_PASSWORD");
        } catch (Exception e) {
            System.out.println("Error al cargar configuración de la base de datos");
        }
    }
    
    private Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(url, user, password);
    }
    
    public void agregarInforme(Informe informe) {
        // Código JDBC para INSERT
        String sqlAgregar="insert into informes(titulo, fecha, estado, archivo, usuario_id) values (?, ?, ?, ?, ?)";
        try(Connection conexion=getConnection();
                PreparedStatement pstmt=conexion.prepareStatement(sqlAgregar))
        {
            pstmt.setString(1,informe.getTitulo());
            pstmt.setDate(2, java.sql.Date.valueOf(informe.getFecha()));
            pstmt.setString(3,informe.getEstado());
            pstmt.setString(4,informe.getArchivo());
            pstmt.setInt(5,informe.getUsuario_id());
            int filas=pstmt.executeUpdate();
            if(filas>0)
            {
                System.out.println("Informe agregado correctamente");
            }
        } catch(SQLException e)
        {
            System.out.println("Error al agregar informe: " + e.getMessage());
        }
    }
    
    public List<Informe> listarPorUsuario(int id_usuario) {
        List<Informe> lista=new ArrayList<>();
        String listar="select * from informes where usuario_id=?";
        try(Connection conexion=getConnection();
                PreparedStatement pstmt=conexion.prepareStatement(listar))
        {
            pstmt.setInt(1, id_usuario);
            ResultSet rs=pstmt.executeQuery();
            while(rs.next())
            {
                Informe i=new Informe();
                
                i.setId(rs.getInt("id"));
                i.setTitulo(rs.getString("titulo"));
                i.setFecha(rs.getDate("fecha").toLocalDate());
                i.setEstado(rs.getString("estado"));
                i.setArchivo(rs.getString("archivo"));
                i.setUsuario_id(rs.getInt("usuario_id"));
                i.setMotivoRechazo(rs.getString("motivo_rechazo"));
                lista.add(i);
            }
            
        } catch(SQLException e)
        {
            System.out.println("Error al listar informes por usuarios: " + e.getMessage());
        }
        return lista;
    }
    
    public Informe buscarInformePorId(int idInforme)
    {
        Informe i=null;
        String sqlBuscarInforme="select * from informes where id = ?";
        try(Connection conexion = getConnection();
                PreparedStatement pstmt = conexion.prepareStatement(sqlBuscarInforme))
        {
            pstmt.setInt(1, idInforme);
            ResultSet rs=pstmt.executeQuery();
            if(rs.next())
            {
                i = new Informe();
                i.setId(rs.getInt("id"));
                i.setTitulo(rs.getString("titulo"));
                i.setFecha(rs.getDate("fecha").toLocalDate());
                i.setEstado(rs.getString("estado"));
                i.setArchivo(rs.getString("archivo"));
                i.setUsuario_id(rs.getInt("usuario_id"));
                i.setMotivoRechazo(rs.getString("motivo_rechazo"));
            }else
            {
            }
        } catch(SQLException e)
        {
            System.out.println("Error al buscar informe por id: " + e.getMessage());
        }
        
        return i;
    }
    
    
    public void actualizarEstado(int idInforme, String nuevoEstado, String motivoRechazo) {
        String sql = "UPDATE informes SET estado = ?, motivo_rechazo = ? WHERE id = ?";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setString(2, motivoRechazo);
            pstmt.setInt(3, idInforme);
            int filasAfectadas=pstmt.executeUpdate();
            if(filasAfectadas==1)
            {
                System.out.println("Estado actualizado a: " + nuevoEstado);
            }else
            {
                System.out.println("Ha ocurrido un error al actualizar un estado");
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar estado: " + e.getMessage());
        }
    }
    
    public Usuario buscarPorEmailYPassword(String email, String password) {
        String sql = "select id,nombre,email,rol from usuarios where email = ? and password = ?";
        try (Connection conexion = getConnection();
            PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs =pstmt.executeQuery();
            if(rs.next())
            {
                Usuario u=new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setRol(rs.getString("rol"));
                return u;
            }
        } catch (SQLException e) {
            System.out.println("Error encontrar el usuario por gmail y password: " + e.getMessage());
        }
        return null;
    }
    
    
    public void actualizarInforme(Informe informe) {
        String sql = "UPDATE informes SET titulo = ?, archivo = ?, estado = ? WHERE id = ?";
        try (Connection conexion = getConnection();
            PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, informe.getTitulo());
            pstmt.setString(2, informe.getArchivo());
            pstmt.setString(3, informe.getEstado());
            pstmt.setInt(4, informe.getId());
            pstmt.executeUpdate();
            System.out.println("Informe actualizado");
        } catch (SQLException e) {
            System.out.println("Error al actualizar informe: " + e.getMessage());
        }
    }
    
    public void eliminarInforme(int id) {
        // Primero obtener el nombre del archivo para borrarlo físicamente
        String sqlSelect = "SELECT archivo FROM informes WHERE id = ?";
        String sqlDelete = "DELETE FROM informes WHERE id = ?";

        try (Connection conexion = getConnection()) {
            // Obtener nombre del archivo
            String archivo = null;
            try (PreparedStatement pstmt = conexion.prepareStatement(sqlSelect)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    archivo = rs.getString("archivo");
                }
            }

            // Eliminar registro
            try (PreparedStatement pstmt = conexion.prepareStatement(sqlDelete)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }

            // Eliminar archivo físico si existe
            if (archivo != null && !archivo.isEmpty()) {
                Path rutaArchivo = Paths.get(System.getProperty("user.dir"), "uploads", archivo);
                try {
                    Files.deleteIfExists(rutaArchivo);
                    System.out.println("Archivo eliminado: " + archivo);
                } catch (IOException e) {
                    System.out.println("Ha ocurrido un error al eliminar el archivo");
                }
            }

            System.out.println("Informe eliminado con ID: " + id);
        } catch (SQLException e) {
            System.out.println("Error al eliminar informe: " + e.getMessage());
        }
    }
    
    public List<Usuario> listarTutores() {
        List<Usuario> tutores = new ArrayList<>();
        String sql = "SELECT id, nombre, email FROM usuarios WHERE rol = 'tutor'";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                u.setRol("tutor");
                tutores.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar tutores: " + e.getMessage());
        }
        return tutores;
    }
    
    public void crearTarea(Tarea tarea) {
        String sql = "INSERT INTO tareas (titulo, descripcion, fecha_limite, activo) VALUES (?, ?, ?, ?)";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, tarea.getTitulo());
            pstmt.setString(2, tarea.getDescripcion());
            pstmt.setDate(3, java.sql.Date.valueOf(tarea.getFechaLimite()));
            pstmt.setBoolean(4, tarea.isActivo());
            pstmt.executeUpdate();
            System.out.println("Tarea creada correctamente");
        } catch (SQLException e) {
            System.out.println("Error al crear tarea: " + e.getMessage());
        }
    }
    
    public List<Tarea> listarTareas() {
        List<Tarea> tareas = new ArrayList<>();
        String sql = "SELECT * FROM tareas ORDER BY fecha_limite ASC";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Tarea t = new Tarea();
                t.setId(rs.getInt("id"));
                t.setTitulo(rs.getString("titulo"));
                t.setDescripcion(rs.getString("descripcion"));
                t.setFechaLimite(rs.getDate("fecha_limite").toLocalDate());
                t.setActivo(rs.getBoolean("activo"));
                tareas.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar tarea: " + e.getMessage());
        }
        return tareas;
    }
    
    public List<Tarea> listarTareasActivas() {
    List<Tarea> tareas = new ArrayList<>();
    // Modificamos el SQL para traer solo las activas
    String sql = "SELECT * FROM tareas WHERE activo = true ORDER BY fecha_limite ASC";
    try (Connection conexion = getConnection();
         PreparedStatement pstmt = conexion.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {
        while (rs.next()) {
            Tarea t = new Tarea();
            t.setId(rs.getInt("id"));
            t.setTitulo(rs.getString("titulo"));
            t.setDescripcion(rs.getString("descripcion"));
            t.setFechaLimite(rs.getDate("fecha_limite").toLocalDate());
            t.setActivo(rs.getBoolean("activo"));
            tareas.add(t);
        }
    } catch (SQLException e) {
        System.out.println("Error al listar tareas activas: " + e.getMessage());
    }
    return tareas;
}

    
    public Tarea buscarTareaPorId(int id) {
        String sql = "SELECT * FROM tareas WHERE id = ?";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Tarea t = new Tarea();
                t.setId(rs.getInt("id"));
                t.setTitulo(rs.getString("titulo"));
                t.setDescripcion(rs.getString("descripcion"));
                t.setFechaLimite(rs.getDate("fecha_limite").toLocalDate());
                t.setActivo(rs.getBoolean("activo"));
                return t;
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar tarea por id: " + e.getMessage());
        }
        return null;
    }
    
    public void actualizarTarea(Tarea tarea) {
        String sql = "UPDATE tareas SET titulo = ?, descripcion = ?, fecha_limite = ?, activo = ? WHERE id = ?";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, tarea.getTitulo());
            pstmt.setString(2, tarea.getDescripcion());
            pstmt.setDate(3, java.sql.Date.valueOf(tarea.getFechaLimite()));
            pstmt.setBoolean(4, tarea.isActivo());
            pstmt.setInt(5, tarea.getId());
            pstmt.executeUpdate();
            System.out.println("Tarea actualizada");
        } catch (SQLException e) {
            System.out.println("Error al actualizar tarea: " + e.getMessage());
        }
    }

    public void eliminarTarea(int id) {
        String sql = "DELETE FROM tareas WHERE id = ?";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Tarea eliminada");
        } catch (SQLException e) {
            System.out.println("Error al eliminar tarea: " + e.getMessage());
        }
    }
    
    // ========== FORMATOS ==========

    public void agregarFormato(Formato formato) {
        String sql = "INSERT INTO formatos (nombre, descripcion, archivo, fecha_subida) VALUES (?, ?, ?, ?)";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, formato.getNombre());
            pstmt.setString(2, formato.getDescripcion());
            pstmt.setString(3, formato.getArchivo());
            pstmt.setDate(4, java.sql.Date.valueOf(formato.getFechaSubida()));
            pstmt.executeUpdate();
            System.out.println("Formato agregado correctamente");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Formato> listarFormatos() {
        List<Formato> formatos = new ArrayList<>();
        String sql = "SELECT * FROM formatos ORDER BY fecha_subida DESC";
        try (Connection conexion = getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Formato f = new Formato();
                f.setId(rs.getInt("id"));
                f.setNombre(rs.getString("nombre"));
                f.setDescripcion(rs.getString("descripcion"));
                f.setArchivo(rs.getString("archivo"));
                f.setFechaSubida(rs.getDate("fecha_subida").toLocalDate());
                formatos.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return formatos;
    }

    public void eliminarFormato(int id) {
        // Primero obtener nombre del archivo para borrarlo físicamente
        String sqlSelect = "SELECT archivo FROM formatos WHERE id = ?";
        String sqlDelete = "DELETE FROM formatos WHERE id = ?";

        try (Connection conexion = getConnection()) {
            String archivo = null;
            try (PreparedStatement pstmt = conexion.prepareStatement(sqlSelect)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    archivo = rs.getString("archivo");
                }
            }

            try (PreparedStatement pstmt = conexion.prepareStatement(sqlDelete)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }

            // Borrar archivo físico si existe
            if (archivo != null && !archivo.isEmpty()) {
                Path rutaArchivo = Paths.get(System.getProperty("user.dir"), "uploads", "formatos", archivo);
                try {
                    boolean borrado=Files.deleteIfExists(rutaArchivo);
                    if (borrado) {
                        System.out.println("Éxito: el archivo existía y fue borrado.");
                    } else {
                        System.out.println("Alerta: El archivo NO existía en el disco (posible error de ruta).");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Formato eliminado");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean cambiarPassword(String vieja, String nueva, int id)
    {
        String sql = "UPDATE usuarios SET password=? WHERE id=? AND password=?";
        try(Connection conexion = getConnection();
                PreparedStatement pstmt = conexion.prepareStatement(sql))
        {
            pstmt.setString(1, nueva);
            pstmt.setInt(2, id);
            pstmt.setString(3, vieja);
            int filas=pstmt.executeUpdate();
            if(filas==0)
            {
                System.out.println("No se modifico ningun registro en cambiarPassword");
                return false;
            }
            
            return true;
        }catch(SQLException e)
        {
            System.out.println("Ha ocurrido un error en el metodo cambiarPassword de la clase BaseDatos");
            return false;
        }
    }
}
