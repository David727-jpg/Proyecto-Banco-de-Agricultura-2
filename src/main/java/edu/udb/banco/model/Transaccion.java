package edu.udb.banco.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "transacciones")
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transaccion")
    private int idTransaccion;

    @Column(name = "monto", precision = 12, scale = 2, nullable = false)
    private BigDecimal monto;

    // "DEPOSITO", "RETIRO", "TRANSFERENCIA"
    @Column(name = "tipo", length = 50, nullable = false)
    private String tipo;

    @Column(name = "cuenta_origen", length = 20)
    private String cuentaOrigen;

    @Column(name = "cuenta_destino", length = 20)
    private String cuentaDestino;

    // Empleado o dependiente que ejecutó la operación
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_ejecutor")
    private Usuario usuarioEjecutor;

    // Comisión del 5% para el dependiente
    @Column(name = "comision_dependiente", precision = 10, scale = 2)
    private BigDecimal comisionDependiente;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_transaccion")
    private Date fechaTransaccion;

    public Transaccion() {}

    public int getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(int idTransaccion) { this.idTransaccion = idTransaccion; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCuentaOrigen() { return cuentaOrigen; }
    public void setCuentaOrigen(String cuentaOrigen) { this.cuentaOrigen = cuentaOrigen; }

    public String getCuentaDestino() { return cuentaDestino; }
    public void setCuentaDestino(String cuentaDestino) { this.cuentaDestino = cuentaDestino; }

    public Usuario getUsuarioEjecutor() { return usuarioEjecutor; }
    public void setUsuarioEjecutor(Usuario usuarioEjecutor) { this.usuarioEjecutor = usuarioEjecutor; }

    public BigDecimal getComisionDependiente() { return comisionDependiente; }
    public void setComisionDependiente(BigDecimal comisionDependiente) { this.comisionDependiente = comisionDependiente; }

    public Date getFechaTransaccion() { return fechaTransaccion; }
    public void setFechaTransaccion(Date fechaTransaccion) { this.fechaTransaccion = fechaTransaccion; }
}
