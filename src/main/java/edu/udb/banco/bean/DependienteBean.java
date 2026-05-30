package edu.udb.banco.bean;

import edu.udb.banco.model.Rol;
import edu.udb.banco.model.Usuario;
import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

@ManagedBean(name = "dependienteBean")
@ViewScoped
public class DependienteBean {

    private Usuario nuevo = new Usuario();
    private String telefono;
    private String nombreComercio;
    private String tipoComercio = "FARMACIA";
    private String direccionComercio;
    private String municipio;

    public void registrar() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            // Rol ID 2 = DEPENDIENTE
            Rol rolDependiente = session.get(Rol.class, 2);
            nuevo.setRol(rolDependiente);
            session.save(nuevo);
            tx.commit();

            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Dependiente " + nuevo.getNombreCompleto() + " registrado exitosamente.", null));
            limpiar();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error al registrar dependiente: " + e.getMessage(), null));
        } finally { session.close(); }
    }

    public void limpiar() {
        nuevo             = new Usuario();
        telefono          = null;
        nombreComercio    = null;
        tipoComercio      = "FARMACIA";
        direccionComercio = null;
        municipio         = null;
    }

    // Getters / Setters
    public Usuario getNuevo() { return nuevo; }
    public void setNuevo(Usuario u) { this.nuevo = u; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String t) { this.telefono = t; }
    public String getNombreComercio() { return nombreComercio; }
    public void setNombreComercio(String n) { this.nombreComercio = n; }
    public String getTipoComercio() { return tipoComercio; }
    public void setTipoComercio(String t) { this.tipoComercio = t; }
    public String getDireccionComercio() { return direccionComercio; }
    public void setDireccionComercio(String d) { this.direccionComercio = d; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String m) { this.municipio = m; }
}
