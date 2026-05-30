package edu.udb.banco.bean;

import edu.udb.banco.model.Usuario;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;

/**
 * Guarda al usuario que está logueado durante toda su sesión.
 * Disponible en todas las vistas con #{sessionBean}
 */
@ManagedBean(name = "sessionBean")
@SessionScoped
public class SessionBean {

    private Usuario usuarioActual;

    public Usuario getUsuarioActual() { return usuarioActual; }
    public void setUsuarioActual(Usuario u) { this.usuarioActual = u; }

    public boolean isLogueado() { return usuarioActual != null; }

    public String getRol() {
        if (usuarioActual == null) return "";
        return usuarioActual.getRol().getNombreRol();
    }

    /** Cierra la sesión y redirige al login */
    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }
}
