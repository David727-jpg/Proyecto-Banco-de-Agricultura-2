package edu.udb.banco.bean;

import edu.udb.banco.model.Usuario;
import edu.udb.banco.service.UsuarioService;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

@ManagedBean(name = "loginBean")
@RequestScoped
public class LoginBean {

    private String email;
    private String password;

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final UsuarioService usuarioService = new UsuarioService();

    public String login() {
        try {
            Usuario usuario = usuarioService.login(email, password);

            if (usuario == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Credenciales incorrectas.", null));
                return null;
            }

            sessionBean.setUsuarioActual(usuario);

            // Redirección directa con ExternalContext
            String rol = usuario.getRol().getNombreRol();
            String contextPath = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestContextPath();

            String url;
            switch (rol) {
    case "CLIENTE":
        url = contextPath + "/cliente/inicio.xhtml";
        break;
    case "CAJERO":
        url = contextPath + "/cajero/inicio.xhtml";
        break;
    case "GERENTE_SUCURSAL":
        url = contextPath + "/gerente_sucursal/inicio.xhtml";
        break;
    case "GERENTE_GENERAL":
        url = contextPath + "/gerente_general/inicio.xhtml";
        break;
    default:
        url = contextPath + "/login.xhtml";
}

            FacesContext.getCurrentInstance()
                .getExternalContext().redirect(url);

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error: " + e.getMessage(), null));
        }
        return null;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}