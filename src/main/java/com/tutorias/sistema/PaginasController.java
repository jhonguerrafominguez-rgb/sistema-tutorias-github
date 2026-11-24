package com.tutorias.sistema;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaginasController {
    
    @GetMapping("/login")
    public String login()
    {
        return "login";
    }
    
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model)
    {
        Sistema sistema=new Sistema();
        Usuario usuario=sistema.buscarPorEmailYPassword(email, password);
        
        if(usuario==null)
        {
            model.addAttribute("error", "Credenciales incorrectas");
            return "login";
        }
        
        // Guardar usuario en sesión
        session.setAttribute("usuario", usuario);
        // Redirigir según el rol
        if("tutor".equalsIgnoreCase(usuario.getRol()))
        {
            return "redirect:/tutor/dashboard";
        }else if ("coordinador".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/coordinador/tutores";
        }
        return "login";
    }
    
    // Recordar en el commin que se aplico a todos los metodos para validar el rol del usuario 1/11/2026
    //nuevo metodo de validacion de usuario para no repetir constantemente los dos if en cada controlador
    private boolean estaLogueadoComo(Usuario usuario, String rolRequerido)
    {
        return usuario!=null && rolRequerido.equalsIgnoreCase(usuario.getRol());
    }
    
    @GetMapping("/tutor/dashboard")
    public String tutorDashboard(HttpSession session, Model model)
    {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if(!estaLogueadoComo(usuario, "tutor"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        List<Informe> informes = sistema.listarPorUsuario(usuario.getId());
        model.addAttribute("informes", informes);
        return "tutor/dashboard";
    }
    
    
    @GetMapping("/tutor/subir-informe")
    public String subirInforme(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "tutor"))
        {
            return "redirect:/login";
        }
            return "tutor/subir-informe";
    }
    
    @PostMapping("/tutor/guardar-informe")
    public String guardarInforme(@RequestParam String titulo,
                                 @RequestParam("archivo") MultipartFile archivo,
                                 HttpSession session) 
    {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
            if(!estaLogueadoComo(usuario, "tutor"))
            {
                return "redirect:/login";
            }
            // Crear carpeta uploads si no existe
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "uploads");
            if (!Files.exists(uploadPath)) {
                try {
                    Files.createDirectories(uploadPath);
                } catch (IOException e) {
                    System.out.println("Error al crear el directorio en guardarInforme: " + e.getMessage());
                    // Detenemos todo y lo enviamos al dashboard con un aviso
                    return "redirect:/tutor/dashboard?error=carpeta"; 
                }
            }

            // Generar nombre único para el archivo
            String nombreArchivo = System.currentTimeMillis() + "_" + 
                    Paths.get(archivo.getOriginalFilename()).getFileName().toString();
            Path filePath = uploadPath.resolve(nombreArchivo);
            try {
                archivo.transferTo(filePath.toFile());
            } catch (IOException e) {
                System.out.println("Error al guardar el archivo en guardarinforme: " + e.getMessage());
                return "redirect:/tutor/dashboard?error=archivo"; 
            }

            // Guardar solo el nombre del archivo en la BD
            Informe i = new Informe();
            i.setTitulo(titulo);
            i.setFecha(LocalDate.now());
            i.setEstado("pendiente");
            i.setArchivo(nombreArchivo);
            i.setUsuario_id(usuario.getId());

            Sistema sistema = new Sistema();
            sistema.agregarInforme(i);

            return "redirect:/tutor/dashboard";
    }
    
    @GetMapping("/tutor/eliminar-informe")
    public String eliminarInforme(@RequestParam int id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "tutor"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        Informe informe = sistema.buscarInformePorId(id);

        // Verificar que el informe existe y pertenece al tutor
        if (informe == null || informe.getUsuario_id() != usuario.getId()) {
            return "redirect:/tutor/dashboard";
        }

        // Solo puede eliminar si está pendiente o rechazado
        if (!"pendiente".equals(informe.getEstado()) && !"rechazado".equals(informe.getEstado())) {
            return "redirect:/tutor/dashboard";
        }

        sistema.eliminarInforme(id);

        return "redirect:/tutor/dashboard";
    }
    
    @GetMapping("/tutor/editar-informe")
    public String editarInforme(@RequestParam int id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "tutor"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        Informe informe = sistema.buscarInformePorId(id);

        // Verificar que el informe pertenece al tutor
        if (informe == null || informe.getUsuario_id() != usuario.getId()) {
            return "redirect:/tutor/dashboard";
        }

        model.addAttribute("informe", informe);
        return "tutor/editar-informe";
    }
    
    @PostMapping("/tutor/actualizar-informe")
    public String actualizarInforme(@RequestParam int id,
                                    @RequestParam String titulo,
                                    @RequestParam(value = "archivo", required = false) MultipartFile archivo,
                                    HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "tutor"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        Informe informe = sistema.buscarInformePorId(id);

        if (informe == null || informe.getUsuario_id() != usuario.getId()) {
            return "redirect:/tutor/dashboard";
        }

        // Actualizar título
        informe.setTitulo(titulo);

        // Si se subió un nuevo archivo, reemplazar
        if (archivo != null && !archivo.isEmpty()) {
            // Borrar archivo anterior si existe
            String archivoViejo = informe.getArchivo();
            if (archivoViejo != null && !archivoViejo.isEmpty()) {
                Path rutaViejo = Paths.get(System.getProperty("user.dir"),"uploads",archivoViejo);
                try {
                    Files.deleteIfExists(rutaViejo);
                } catch (IOException e) {
                    System.out.println("Error al eliminar informe en actualizarInforme: " + e.getMessage());
                }
            }

            // Guardar nuevo archivo
            String nombreArchivo = System.currentTimeMillis() + "_" + 
                    Paths.get(archivo.getOriginalFilename()).getFileName().toString();
            Path rutaArchivo = Paths.get(System.getProperty("user.dir"), "uploads", nombreArchivo);
            try {
                archivo.transferTo(rutaArchivo);
                informe.setArchivo(nombreArchivo);
            } catch (IOException e) {
                System.out.println("Error al tranferir ruta en actualizarInforme: " + e.getMessage());
                return "redirect:/tutor/dashboard";
            }
        }

        // Si el informe estaba rechazado, volver a pendiente
        if ("rechazado".equals(informe.getEstado())) {
            informe.setEstado("pendiente");
        }

        sistema.actualizarInforme(informe);

        return "redirect:/tutor/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) 
    {
        session.invalidate();
        return "redirect:/login";
    }
    
    @GetMapping("/coordinador/tutores")
    public String listarTutores(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        List<Usuario> tutores = sistema.listarTutores();
        model.addAttribute("tutores", tutores);
        return "coordinador/tutores";
    }
    
    @PostMapping("/coordinador/cambiar-estado")
    public String cambiarEstado(@RequestParam int id,
                                @RequestParam String estado,
                                @RequestParam int tutorId) {
        Sistema sistema = new Sistema();
        // Para aprobar, el motivo es null
        sistema.actualizarEstado(id, estado, null);
        return "redirect:/coordinador/informes?tutorId=" + tutorId;
    }
    
    @GetMapping("/coordinador/informes")
    public String verInformesTutor(@RequestParam int tutorId, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        List<Informe> informes = sistema.listarPorUsuario(tutorId);
        model.addAttribute("informes", informes);
        model.addAttribute("tutorId", tutorId);
        return "coordinador/informes-por-tutor";
    }
    
    @GetMapping("/uploads/{nombreArchivo}")
    public ResponseEntity<Resource> servirArchivo(@PathVariable String nombreArchivo,
            HttpSession session) 
    {
        try {
            
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            Path rutaArchivo = Paths.get(System.getProperty("user.dir"), "uploads", nombreArchivo);
            Resource recurso = new UrlResource(rutaArchivo.toUri());

            if (recurso.exists() || recurso.isReadable()) {
                // Detectar tipo de archivo
                String tipoArchivo = "application/octet-stream";
                String nombre = recurso.getFilename();
                if (nombre != null) {
                    if (nombre.endsWith(".pdf")) {
                    tipoArchivo = "application/pdf";
                    } else if (nombre.endsWith(".jpg") || nombre.endsWith(".jpeg")) {
                        tipoArchivo = "image/jpeg";
                    } else if (nombre.endsWith(".png")) {
                        tipoArchivo = "image/png";
                    } else if (nombre.endsWith(".doc")) {
                        tipoArchivo = "application/msword";
                    } else if (nombre.endsWith(".docx")) {
                        tipoArchivo = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                    } else if (nombre.endsWith(".xls")) {
                        tipoArchivo = "application/vnd.ms-excel";
                    } else if (nombre.endsWith(".xlsx")) {
                        tipoArchivo = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                    }
                }
                
                String nombreOriginal = recurso.getFilename().replaceFirst("^\\d+_", "");

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, tipoArchivo)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreOriginal + "\"")
                        .body(recurso);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/coordinador/motivo-rechazo")
    public String mostrarMotivoRechazo(
            @RequestParam int id, 
            @RequestParam int tutorId, 
            Model model,
            HttpSession session) {
        
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
        
        model.addAttribute("id", id);
        model.addAttribute("tutorId", tutorId);
        return "coordinador/motivo-rechazo";
    }
    
    @PostMapping("/coordinador/guardar-motivo")
    public String guardarMotivoRechazo(@RequestParam int id,
                                       @RequestParam int tutorId,
                                       @RequestParam String motivo,
                                       HttpSession session) {
        
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
    
        Sistema sistema = new Sistema();
        
        sistema.actualizarEstado(id, "rechazado", motivo);
        return "redirect:/coordinador/informes?tutorId=" + tutorId;
    }
    
    @GetMapping("/coordinador/eliminar-informe")
    public String eliminarInformeCoordinador(@RequestParam int id,
                                             @RequestParam int tutorId,
                                             HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        Informe informe = sistema.buscarInformePorId(id);

        // Solo puede eliminar si está pendiente o rechazado
        if (informe != null && ("pendiente".equals(informe.getEstado()) || "rechazado".equals(informe.getEstado()))) {
            sistema.eliminarInforme(id);
        }

        return "redirect:/coordinador/informes?tutorId=" + tutorId;
    }
    
    // ========== TAREAS ==========

    // Listar tareas (coordinador)
    @GetMapping("/coordinador/tareas")
    public String listarTareas(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
        Sistema sistema = new Sistema();
        model.addAttribute("tareas", sistema.listarTareas());
        return "coordinador/tareas";
    }

    // Formulario nueva tarea
    @GetMapping("/coordinador/tareas/nueva")
    public String nuevaTarea(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
        model.addAttribute("tarea", null);
        return "coordinador/tarea-form";
    }

    // Guardar nueva tarea
    @PostMapping("/coordinador/tareas/guardar")
    public String guardarTarea(@RequestParam String titulo,
                               @RequestParam String descripcion,
                               @RequestParam String fechaLimite,
                               @RequestParam(required = false) Boolean activo,
                               HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }

        Tarea tarea = new Tarea();
        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);
        tarea.setFechaLimite(LocalDate.parse(fechaLimite));
        tarea.setActivo(activo != null && activo);

        Sistema sistema = new Sistema();
        sistema.crearTarea(tarea);

        return "redirect:/coordinador/tareas";
    }

    // Formulario editar tarea
    @GetMapping("/coordinador/tareas/editar")
    public String editarTarea(@RequestParam int id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
        Sistema sistema = new Sistema();
        Tarea tarea = sistema.buscarTareaPorId(id);
        model.addAttribute("tarea", tarea);
        return "coordinador/tarea-form";
    }

    // Actualizar tarea
    @PostMapping("/coordinador/tareas/actualizar")
    public String actualizarTarea(@RequestParam int id,
                                  @RequestParam String titulo,
                                  @RequestParam String descripcion,
                                  @RequestParam String fechaLimite,
                                  @RequestParam(required = false) Boolean activo,
                                  HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }

        Tarea tarea = new Tarea();
        tarea.setId(id);
        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);
        tarea.setFechaLimite(LocalDate.parse(fechaLimite));
        tarea.setActivo(activo != null && activo);
        Sistema sistema = new Sistema();
        sistema.actualizarTarea(tarea);

        return "redirect:/coordinador/tareas";
    }

    // Eliminar tarea
    @GetMapping("/coordinador/tareas/eliminar")
    public String eliminarTarea(@RequestParam int id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(!estaLogueadoComo(usuario, "coordinador"))
        {
            return "redirect:/login";
        }
        Sistema sistema = new Sistema();
        sistema.eliminarTarea(id);
        return "redirect:/coordinador/tareas";
    }

    // Ver tareas activas (tutor)
    @GetMapping("/tutor/tareas")
    public String verTareasTutor(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }

        Sistema sistema = new Sistema();
        // Llamamos directamente al nuevo método optimizado
        List<Tarea> tareasActivas = sistema.listarTareasActivas();

        model.addAttribute("tareas", tareasActivas);
        return "tutor/tareas";
    }
    
    // ========== FORMATOS ==========

// Coordinador: listar formatos
@GetMapping("/coordinador/formatos")
public String listarFormatos(HttpSession session, Model model) {
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null || !"coordinador".equals(usuario.getRol())) {
        return "redirect:/login";
    }
    Sistema sistema = new Sistema();
    model.addAttribute("formatos", sistema.listarFormatos());
    return "coordinador/formatos";
}

// Coordinador: mostrar formulario nuevo formato
@GetMapping("/coordinador/formatos/nuevo")
public String nuevoFormato(HttpSession session) {
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    if (usuario == null || !"coordinador".equals(usuario.getRol())) {
        return "redirect:/login";
    }
    return "coordinador/formato-form";
}

    // Coordinador: guardar nuevo formato
    @PostMapping("/coordinador/formatos/guardar")
    public String guardarFormato(@RequestParam String nombre,
                                 @RequestParam String descripcion,
                                 @RequestParam("archivo") MultipartFile archivo,
                                 HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"coordinador".equals(usuario.getRol())) {
            return "redirect:/login";
        }

        // Crear carpeta formatos si no existe
        String uploadDir = System.getProperty("user.dir") + "/uploads/formatos/";
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Guardar archivo
        String nombreArchivo = System.currentTimeMillis() + "_" + archivo.getOriginalFilename();
        Path filePath = uploadPath.resolve(nombreArchivo);
        try {
            archivo.transferTo(filePath.toFile());
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Guardar en BD
        Formato formato = new Formato();
        formato.setNombre(nombre);
        formato.setDescripcion(descripcion);
        formato.setArchivo(nombreArchivo);
        formato.setFechaSubida(LocalDate.now());

        Sistema sistema = new Sistema();
        sistema.agregarFormato(formato);

        return "redirect:/coordinador/formatos";
    }

    // Coordinador: eliminar formato
    @GetMapping("/coordinador/formatos/eliminar")
    public String eliminarFormato(@RequestParam int id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !"coordinador".equals(usuario.getRol())) {
            return "redirect:/login";
        }
        Sistema sistema = new Sistema();
        sistema.eliminarFormato(id);
        return "redirect:/coordinador/formatos";
    }

    // Tutor: ver formatos
    @GetMapping("/tutor/formatos")
    public String verFormatosTutor(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        Sistema sistema = new Sistema();
        model.addAttribute("formatos", sistema.listarFormatos());
        return "tutor/formatos";
    }
    
    @GetMapping("/uploads/formatos/{nombreArchivo}")
    public ResponseEntity<Resource> servirFormato(@PathVariable String nombreArchivo) {
        try {
            Path rutaArchivo = Paths.get(System.getProperty("user.dir") + "/uploads/formatos/").resolve(nombreArchivo);
            Resource recurso = new UrlResource(rutaArchivo.toUri());

            if (recurso.exists() || recurso.isReadable()) {
                String contentType = "application/octet-stream";
                String nombre = recurso.getFilename();
                if (nombre != null) {
                    if (nombre.endsWith(".pdf")) contentType = "application/pdf";
                    else if (nombre.endsWith(".jpg") || nombre.endsWith(".jpeg")) contentType = "image/jpeg";
                    else if (nombre.endsWith(".png")) contentType = "image/png";
                    else if (nombre.endsWith(".doc")) contentType = "application/msword";
                    else if (nombre.endsWith(".docx")) contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                    else if (nombre.endsWith(".xls")) contentType = "application/vnd.ms-excel";
                    else if (nombre.endsWith(".xlsx")) contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                }
                
                String nombreOriginal = recurso.getFilename().replaceFirst("^\\d+_", "");

                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, contentType)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreOriginal + "\"")
                        .body(recurso);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/cambiar-password")
    public String mostrarFormularioPassword(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(usuario == null) {
            return "redirect:/login";
        }
        // Devuelve el HTML directo (ej: templates/cambiar-password.html)
        return "cambiar-password"; 
    }
    
    @PostMapping("/cambiar-password")
    public String procesarcambioPassword(@RequestParam String vieja,
            @RequestParam String nueva1, 
            @RequestParam String nueva2, 
            @RequestParam int id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes)
    {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if(usuario==null || usuario.getId()!=id)
        {
            return "redirect:/login";
        }
        Sistema sistema=new Sistema();
        if(!nueva1.equals(nueva2))
        {
            model.addAttribute("error", "Las contraseñas nuevas no coinciden.");
            return "cambiar-password"; 
        }
        if(vieja.equals(nueva1))
        {
            model.addAttribute("error", "La contraseña antigua y la nueva son iguales.");
            return "cambiar-password"; 
        }
        boolean permitirCambio=sistema.cambiarPassword(vieja, nueva1, id);
        if(permitirCambio)
        {
            session.invalidate(); // 2. Destruimos la sesión por seguridad
            
            // 3. Usamos FLASH para que el mensaje sobreviva al REDIRECT
            redirectAttributes.addFlashAttribute("mensajes", "Se ha cerrado la sesión debido a un cambio de contraseña, vuelva a ingresar con la nueva contraseña.");
            return "redirect:/login"; 
        }else
        {
            model.addAttribute("error", "Asegúrese que los datos esten correctamente diligenciados");
            return "cambiar-password"; 
        }
    }
}