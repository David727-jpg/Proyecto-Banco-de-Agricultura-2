package edu.udb.banco.bean;

import edu.udb.banco.dao.BaseDAO;
import edu.udb.banco.model.*;
import edu.udb.banco.service.PrestamoService;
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

@ManagedBean(name = "gerenteSucursalBean")
@ViewScoped
public class GerenteSucursalBean {

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final PrestamoService prestamoService = new PrestamoService();

    // Solicitud de personal
    private SolicitudPersonal solicitud = new SolicitudPersonal();
    private int idRolPropuesto;

    // Datos cargados
    private List<Prestamo>  prestamosEnEspera;
    private List<Prestamo>  todosLosPrestamos;
    private List<Empleado>  empleadosSucursal;

    // Stats
    private int totalEmpleados;
    private int prestamosPendientes;
    private int solicitudesPendientes;

    /** Obtiene el id de la sucursal del gerente logueado */
    private int getIdSucursal() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Empleado emp = session.createQuery(
                "FROM Empleado e WHERE e.usuario.idUsuario = :id AND e.estado = true",
                Empleado.class)
                .setParameter("id", sessionBean.getUsuarioActual().getIdUsuario())
                .uniqueResult();
            return emp != null ? emp.getSucursal().getIdSucursal() : 0;
        } finally { session.close(); }
    }

    public List<Prestamo> getPrestamosEnEspera() {
        if (prestamosEnEspera == null) {
            prestamosEnEspera = prestamoService.listarPendientesPorSucursal(getIdSucursal());
        }
        return prestamosEnEspera;
    }

    public List<Prestamo> getTodosLosPrestamos() {
        if (todosLosPrestamos == null) {
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                todosLosPrestamos = session.createQuery("FROM Prestamo", Prestamo.class).list();
            } finally { session.close(); }
        }
        return todosLosPrestamos;
    }

    public List<Empleado> getEmpleadosSucursal() {
        if (empleadosSucursal == null) {
            int idSucursal = getIdSucursal();
            Session session = HibernateUtil.getSessionFactory().openSession();
            try {
                empleadosSucursal = session.createQuery(
                    "FROM Empleado e WHERE e.sucursal.idSucursal = :id", Empleado.class)
                    .setParameter("id", idSucursal).list();
            } finally { session.close(); }
        }
        return empleadosSucursal;
    }

    /** Aprueba un préstamo */
    public void aprobar(int idPrestamo) {
        prestamoService.aprobarPrestamo(idPrestamo, sessionBean.getUsuarioActual());
        prestamosEnEspera = null;
        todosLosPrestamos = null;
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Préstamo #" + idPrestamo + " aprobado.", null));
    }

    /** Rechaza un préstamo */
    public void rechazar(int idPrestamo) {
        prestamoService.rechazarPrestamo(idPrestamo, sessionBean.getUsuarioActual());
        prestamosEnEspera = null;
        todosLosPrestamos = null;
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Préstamo #" + idPrestamo + " rechazado.", null));
    }

    /** Baja lógica / reactivación de empleado */
    public void toggleEstadoEmpleado(int idEmpleado) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Empleado emp = session.get(Empleado.class, idEmpleado);
            emp.setEstado(!emp.isEstado());
            session.update(emp);
            tx.commit();
            empleadosSucursal = null;
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Estado del empleado actualizado.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        } finally { session.close(); }
    }

    /** Envía solicitud de nuevo personal al Gerente General */
    public void enviarSolicitudPersonal() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Rol rol = session.get(Rol.class, idRolPropuesto);
            int idSucursal = getIdSucursal();
            Sucursal sucursal = session.get(Sucursal.class, idSucursal);

            solicitud.setGerenteSucursal(sessionBean.getUsuarioActual());
            solicitud.setRolPropuesto(rol);
            solicitud.setSucursalDestino(sucursal);
            solicitud.setEstado("EN_ESPERA");

            session.save(solicitud);
            tx.commit();

            solicitud = new SolicitudPersonal();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Solicitud enviada al Gerente General. Estado: EN ESPERA.", null));
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        } finally { session.close(); }
    }

    // Stats
    public int getTotalEmpleados()       { return getEmpleadosSucursal().size(); }
    public int getPrestamosPendientes()  { return getPrestamosEnEspera().size(); }
    public int getSolicitudesPendientes(){ return 0; }

    // Getters / Setters
    public SolicitudPersonal getSolicitud() { return solicitud; }
    public void setSolicitud(SolicitudPersonal s) { this.solicitud = s; }
    public int getIdRolPropuesto() { return idRolPropuesto; }
    public void setIdRolPropuesto(int i) { this.idRolPropuesto = i; }
    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
