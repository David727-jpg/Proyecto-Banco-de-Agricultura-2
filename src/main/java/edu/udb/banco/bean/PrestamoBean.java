package edu.udb.banco.bean;

import edu.udb.banco.model.Usuario;
import edu.udb.banco.service.PrestamoService;
import edu.udb.banco.service.UsuarioService;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;

@ManagedBean(name = "prestamoBean")
@ViewScoped
public class PrestamoBean {

    private String duiCliente;
    private Usuario clienteSeleccionado;
    private BigDecimal montoSolicitado;

    // Resultados del cálculo
    private BigDecimal montoInteres;
    private BigDecimal totalPagar;
    private BigDecimal cuotaMensual;
    private int plazoAnios;

    // Info del rango
    private BigDecimal rangoMin = BigDecimal.ZERO;
    private BigDecimal rangoMax = BigDecimal.ZERO;
    private BigDecimal tasaInteres = BigDecimal.ZERO;
    private BigDecimal cuotaMaxima = BigDecimal.ZERO;

    @ManagedProperty(value = "#{sessionBean}")
    private SessionBean sessionBean;

    private final UsuarioService usuarioService    = new UsuarioService();
    private final PrestamoService prestamoService  = new PrestamoService();

    /** Busca el cliente y carga su rango de préstamo */
    public void buscarCliente() {
        clienteSeleccionado = null;
        if (duiCliente == null || duiCliente.trim().isEmpty()) return;

        clienteSeleccionado = usuarioService.buscarPorDui(duiCliente.trim());
        if (clienteSeleccionado == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "El DUI no se encuentra registrado a un cliente.", null));
            return;
        }

        // Cargar datos del rango según salario
        BigDecimal[] rango = prestamoService.calcularRangoPorSalario(clienteSeleccionado.getSalario());
        rangoMax    = rango[0];
        tasaInteres = rango[1].multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP);
        cuotaMaxima = prestamoService.calcularCuotaMaxima(clienteSeleccionado.getSalario());

        // Rango mínimo según salario
        BigDecimal salario = clienteSeleccionado.getSalario();
        if (salario.compareTo(new BigDecimal("365")) <= 0)       rangoMin = BigDecimal.ONE;
        else if (salario.compareTo(new BigDecimal("600")) <= 0)  rangoMin = new BigDecimal("10001");
        else if (salario.compareTo(new BigDecimal("999.99")) <= 0) rangoMin = new BigDecimal("25001");
        else rangoMin = new BigDecimal("35001");
    }

    /** Se llama por AJAX cuando el usuario escribe el monto — recalcula todo */
    public void calcular(AjaxBehaviorEvent event) {
        if (montoSolicitado == null || clienteSeleccionado == null) return;

        BigDecimal tasa = tasaInteres.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        montoInteres = montoSolicitado.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
        totalPagar   = montoSolicitado.add(montoInteres).setScale(2, RoundingMode.HALF_UP);
        cuotaMensual = cuotaMaxima;
        plazoAnios   = prestamoService.calcularPlazoAnios(montoSolicitado, tasa, cuotaMaxima);
    }

    /** Guarda el préstamo con estado EN_ESPERA */
    public void guardarPrestamo() {
        try {
            prestamoService.crearPrestamo(
                clienteSeleccionado,
                sessionBean.getUsuarioActual(),
                montoSolicitado
            );
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Préstamo registrado. Estado: EN ESPERA de aprobación del gerente.", null));
            limpiar();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    public void limpiar() {
        duiCliente         = null;
        clienteSeleccionado = null;
        montoSolicitado    = null;
        montoInteres       = null;
        totalPagar         = null;
        cuotaMensual       = null;
        plazoAnios         = 0;
    }

    // --- Getters y Setters ---
    public String getDuiCliente() { return duiCliente; }
    public void setDuiCliente(String d) { this.duiCliente = d; }

    public Usuario getClienteSeleccionado() { return clienteSeleccionado; }

    public BigDecimal getMontoSolicitado() { return montoSolicitado; }
    public void setMontoSolicitado(BigDecimal m) { this.montoSolicitado = m; }

    public BigDecimal getMontoInteres() { return montoInteres; }
    public BigDecimal getTotalPagar()   { return totalPagar; }
    public BigDecimal getCuotaMensual() { return cuotaMensual; }
    public int getPlazoAnios()          { return plazoAnios; }
    public BigDecimal getRangoMin()     { return rangoMin; }
    public BigDecimal getRangoMax()     { return rangoMax; }
    public BigDecimal getTasaInteres()  { return tasaInteres; }
    public BigDecimal getCuotaMaxima()  { return cuotaMaxima; }

    public void setSessionBean(SessionBean s) { this.sessionBean = s; }
}
