package edu.udb.banco.bean;

import edu.udb.banco.model.*;
import edu.udb.banco.config.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import java.util.ArrayList;
import java.util.List;

@ManagedBean(name = "gerenteGeneralBean")
@ViewScoped
public class GerenteGeneralBean {

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private Sucursal nuevaSucursal = new Sucursal();
    private int idGerenteSucursalAsignado;
    private int idGerenteCambio;
    private String filtroTipo = "";

    private List<SolicitudPersonal> solicitudesPendientesList;
    private List<Sucursal>          todasSucursales;
    private List<Usuario>           listaGerentesSucursal;
    private List<Transaccion>       transaccionesFiltradas;

    // Stats
    public int getTotalSucursales() {
        return getTodasSucursales().size();
    }
    public int getSolicitudesPendientes() {
        return getSolicitudesPendientesList().size();
    }
    public int getTotalClientes() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return ((Long) session.createQuery(
                "SELECT COUNT(u) FROM Usuario u WHERE u.rol.nombreRol = 'CLIENTE'")
                .uniqueResult()).intValue();
        } finally { session.close(); }
    }
    public int getTotalTransacciones() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return ((Long) session.createQuery("SELECT COUNT(t) FROM Transaccion t")
                .uniqueResult()).intValue();
        } finally { session.close(); }
    }

    /** Carga solicitudes de personal pendientes */
    public List<SolicitudPersonal> getSolicitudesPendientesList() {
        if (solicitudesPendientesList == null) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                solicitudesPendientesList = session.createQuery(
                    "FROM SolicitudPersonal s WHERE s.estado = 'EN_ESPERA'",
                    SolicitudPersonal.class).list();
            } finally { session.close(); }
        }
        return solicitudesPendientesList;
    }

    /** Aprueba solicitud de personal — activa el acceso del empleado */
    public void aprobarSolicitud(int idSolicitud) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SolicitudPersonal sol = session.get(SolicitudPersonal.class, idSolicitud);
            sol.setEstado("APROBADO");
            session.update(sol);
            tx.commit();
            solicitudesPendientesList = null;
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Solicitud aprobada. El empleado ahora tiene acceso al sistema.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        } finally { session.close(); }
    }

    /** Rechaza solicitud de personal */
    public void rechazarSolicitud(int idSolicitud) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            SolicitudPersonal sol = session.get(SolicitudPersonal.class, idSolicitud);
            sol.setEstado("RECHAZADO");
            session.update(sol);
            tx.commit();
            solicitudesPendientesList = null;
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Solicitud rechazada.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        } finally { session.close(); }
    }

    /** Crea una nueva sucursal */
    public void crearSucursal() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            if (idGerenteSucursalAsignado > 0) {
                Usuario gerente = session.get(Usuario.class, idGerenteSucursalAsignado);
                nuevaSucursal.setGerenteSucursal(gerente);
            }
            session.save(nuevaSucursal);
            tx.commit();
            todasSucursales = null;
            nuevaSucursal = new Sucursal();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucursal creada exitosamente.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        } finally { session.close(); }
    }

    /** Cambia el gerente de una sucursal */
    public void cambiarGerente(int idSucursal) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Sucursal suc = session.get(Sucursal.class, idSucursal);
            Usuario nuevoGerente = session.get(Usuario.class, idGerenteCambio);
            suc.setGerenteSucursal(nuevoGerente);
            session.update(suc);
            tx.commit();
            todasSucursales = null;
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Gerente actualizado.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        } finally { session.close(); }
    }

    /** Filtra transacciones por tipo */
    public void filtrarTransacciones() {
        transaccionesFiltradas = null;
        getTransaccionesFiltradas();
    }

    public List<Transaccion> getTransaccionesFiltradas() {
        if (transaccionesFiltradas == null) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                String hql = "FROM Transaccion t";
                if (filtroTipo != null && !filtroTipo.isEmpty()) {
                    hql += " WHERE t.tipo = :tipo";
                }
                hql += " ORDER BY t.fechaTransaccion DESC";

                var query = session.createQuery(hql, Transaccion.class);
                if (filtroTipo != null && !filtroTipo.isEmpty()) {
                    query.setParameter("tipo", filtroTipo);
                }
                transaccionesFiltradas = query.list();
            } finally { session.close(); }
        }
        return transaccionesFiltradas;
    }

    public List<Sucursal> getTodasSucursales() {
        if (todasSucursales == null) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                todasSucursales = session.createQuery("FROM Sucursal", Sucursal.class).list();
            } finally { session.close(); }
        }
        return todasSucursales;
    }

    public List<Usuario> getListaGerentesSucursal() {
        if (listaGerentesSucursal == null) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                listaGerentesSucursal = session.createQuery(
                    "FROM Usuario u WHERE u.rol.nombreRol = 'GERENTE_SUCURSAL'",
                    Usuario.class).list();
            } finally { session.close(); }
        }
        return listaGerentesSucursal;
    }

    // Getters / Setters
    public Sucursal getNuevaSucursal() { return nuevaSucursal; }
    public void setNuevaSucursal(Sucursal s) { this.nuevaSucursal = s; }
    public int getIdGerenteSucursalAsignado() { return idGerenteSucursalAsignado; }
    public void setIdGerenteSucursalAsignado(int i) { this.idGerenteSucursalAsignado = i; }
    public int getIdGerenteCambio() { return idGerenteCambio; }
    public void setIdGerenteCambio(int i) { this.idGerenteCambio = i; }
    public String getFiltroTipo() { return filtroTipo; }
    public void setFiltroTipo(String f) { this.filtroTipo = f; }
    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
