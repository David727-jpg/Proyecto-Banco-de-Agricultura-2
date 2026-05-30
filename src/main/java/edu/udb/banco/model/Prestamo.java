package edu.udb.banco.model;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestamo")
    private int idPrestamo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cajero", nullable = false)
    private Usuario cajero;

    @Column(name = "monto_solicitado", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoSolicitado;

    @Column(name = "tasa_interes", precision = 5, scale = 2, nullable = false)
    private BigDecimal tasaInteres;

    @Column(name = "plazo_anios", nullable = false)
    private int plazoAnios;

    @Column(name = "cuota_mensual", precision = 10, scale = 2, nullable = false)
    private BigDecimal cuotaMensual;

    // "EN_ESPERA", "APROBADO", "RECHAZADO"
    @Column(name = "estado", length = 20, nullable = false)
    private String estado = "EN_ESPERA";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_gerente_sucursal")
    private Usuario gerenteSucursal;

    public Prestamo() {}

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }

    public Usuario getCajero() { return cajero; }
    public void setCajero(Usuario cajero) { this.cajero = cajero; }

    public BigDecimal getMontoSolicitado() { return montoSolicitado; }
    public void setMontoSolicitado(BigDecimal montoSolicitado) { this.montoSolicitado = montoSolicitado; }

    public BigDecimal getTasaInteres() { return tasaInteres; }
    public void setTasaInteres(BigDecimal tasaInteres) { this.tasaInteres = tasaInteres; }

    public int getPlazoAnios() { return plazoAnios; }
    public void setPlazoAnios(int plazoAnios) { this.plazoAnios = plazoAnios; }

    public BigDecimal getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(BigDecimal cuotaMensual) { this.cuotaMensual = cuotaMensual; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Usuario getGerenteSucursal() { return gerenteSucursal; }
    public void setGerenteSucursal(Usuario gerenteSucursal) { this.gerenteSucursal = gerenteSucursal; }
}
