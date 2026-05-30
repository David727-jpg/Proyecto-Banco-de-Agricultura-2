package edu.udb.banco.service;

import edu.udb.banco.dao.PrestamoDAO;
import edu.udb.banco.model.Prestamo;
import edu.udb.banco.model.Usuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Servicio que contiene TODA la lógica de negocio de préstamos.
 * Reglas del caso de estudio implementadas aquí.
 */
public class PrestamoService {

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();

    /**
     * Determina el monto máximo y tasa de interés según el salario.
     * Retorna arreglo: [montoMaximo, tasaInteres]
     */
    public BigDecimal[] calcularRangoPorSalario(BigDecimal salario) {
        BigDecimal montoMax;
        BigDecimal tasa;

        if (salario.compareTo(new BigDecimal("365.00")) <= 0) {
            montoMax = new BigDecimal("10000");
            tasa = new BigDecimal("0.03");
        } else if (salario.compareTo(new BigDecimal("600.00")) <= 0) {
            montoMax = new BigDecimal("25000");
            tasa = new BigDecimal("0.03");
        } else if (salario.compareTo(new BigDecimal("999.99")) <= 0) {
            montoMax = new BigDecimal("35000");
            tasa = new BigDecimal("0.04");
        } else {
            montoMax = new BigDecimal("50000");
            tasa = new BigDecimal("0.05");
        }

        return new BigDecimal[]{montoMax, tasa};
    }

    /**
     * Calcula la cuota mensual máxima permitida (30% del salario).
     */
    public BigDecimal calcularCuotaMaxima(BigDecimal salario) {
        return salario.multiply(new BigDecimal("0.30")).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula el plazo en años del préstamo.
     * Fórmula: (monto + intereses) / cuotaMensual / 12
     */
    public int calcularPlazoAnios(BigDecimal monto, BigDecimal tasa, BigDecimal cuotaMensual) {
        BigDecimal deudaTotal = monto.add(monto.multiply(tasa));
        BigDecimal meses = deudaTotal.divide(cuotaMensual, 0, RoundingMode.CEILING);
        return meses.divide(new BigDecimal("12"), 0, RoundingMode.CEILING).intValue();
    }

    /**
     * Crea un nuevo préstamo con estado EN_ESPERA.
     * Valida que el monto no supere el máximo permitido.
     */
    public Prestamo crearPrestamo(Usuario cliente, Usuario cajero, BigDecimal montoSolicitado) {
        BigDecimal[] rango = calcularRangoPorSalario(cliente.getSalario());
        BigDecimal montoMax = rango[0];
        BigDecimal tasa = rango[1];

        if (montoSolicitado.compareTo(montoMax) > 0) {
            throw new IllegalArgumentException(
                "El monto solicitado supera el máximo permitido de $" + montoMax);
        }

        BigDecimal cuotaMaxima = calcularCuotaMaxima(cliente.getSalario());
        int plazo = calcularPlazoAnios(montoSolicitado, tasa, cuotaMaxima);

        Prestamo prestamo = new Prestamo();
        prestamo.setCliente(cliente);
        prestamo.setCajero(cajero);
        prestamo.setMontoSolicitado(montoSolicitado);
        prestamo.setTasaInteres(tasa.multiply(new BigDecimal("100")));
        prestamo.setCuotaMensual(cuotaMaxima);
        prestamo.setPlazoAnios(plazo);
        prestamo.setEstado("EN_ESPERA");

        prestamoDAO.guardar(prestamo);
        return prestamo;
    }

    public void aprobarPrestamo(int idPrestamo, Usuario gerente) {
        Prestamo p = prestamoDAO.buscarPorId(idPrestamo);
        p.setEstado("APROBADO");
        p.setGerenteSucursal(gerente);
        prestamoDAO.actualizar(p);
    }

    public void rechazarPrestamo(int idPrestamo, Usuario gerente) {
        Prestamo p = prestamoDAO.buscarPorId(idPrestamo);
        p.setEstado("RECHAZADO");
        p.setGerenteSucursal(gerente);
        prestamoDAO.actualizar(p);
    }

    public List<Prestamo> listarPendientesPorSucursal(int idSucursal) {
        return prestamoDAO.listarPendientesPorSucursal(idSucursal);
    }
}
