package com.garaje.facade;

import com.garaje.model.Vehiculo;
import com.garaje.persistence.VehiculoDAO;
import com.garaje.exception.BusinessException;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Fachada para operaciones sobre vehículos.
 * Aquí se implementan las reglas de negocio antes de invocar al DAO.
 */
@Stateless
public class VehiculoFacade {

    @Resource(lookup = "jdbc/myPool")
    private DataSource ds;

    // Lista de colores permitidos
    private static final List<String> COLORES_VALIDOS = Arrays.asList("Rojo", "Blanco", "Negro", "Azul", "Gris");

    /** Lista todos los vehículos */
    public List<Vehiculo> listar() throws SQLException {
        try (Connection con = ds.getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.listar();
        }
    }

    /** Busca un vehículo por id */
    public Vehiculo buscarPorId(int id) throws SQLException {
        try (Connection con = ds.getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            return dao.buscarPorId(id);
        }
    }

    /** Agrega vehículo con validaciones de negocio */
    public void agregar(Vehiculo v) throws SQLException, BusinessException {
        try (Connection con = ds.getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);

            // Regla 1: placa duplicada
            if (dao.existePlaca(v.getPlaca())) {
                throw new BusinessException("Ya existe un vehículo con esa placa.");
            }

            // Regla 2: propietario no vacío y >= 5 caracteres
            if (v.getPropietario() == null || v.getPropietario().trim().length() < 5) {
                throw new BusinessException("El propietario debe tener al menos 5 caracteres.");
            }

            // Regla 3: marca, modelo y placa con mínimo 3 caracteres
            if (v.getMarca().length() < 3 || v.getModelo().length() < 3 || v.getPlaca().length() < 3) {
                throw new BusinessException("Marca, modelo y placa deben tener al menos 3 caracteres.");
            }

            // Regla 4: color válido
            if (!COLORES_VALIDOS.contains(v.getColor())) {
                throw new BusinessException("El color debe estar en la lista permitida: " + COLORES_VALIDOS);
            }

            // Regla 5: modelo no mayor a 20 años de antigüedad
            int anioActual = java.time.Year.now().getValue();
            try {
                int anioModelo = Integer.parseInt(v.getModelo());
                if (anioModelo < anioActual - 20) {
                    throw new BusinessException("El vehículo no puede tener más de 20 años de antigüedad.");
                }
            } catch (NumberFormatException e) {
                throw new BusinessException("El modelo debe ser un año válido (ejemplo: 2015).");
            }

            // Regla 9: validar SQL Injection (simulada)
            if (v.getPlaca().contains(";") || v.getMarca().contains(";") || v.getPropietario().contains(";")) {
                throw new BusinessException("Entrada no válida: posible inyección SQL detectada.");
            }

            // Regla 10: Ferrari → enviar notificación (simulada)
            if (v.getMarca().equalsIgnoreCase("Ferrari")) {
                System.out.println("⚠ Notificación: Se agregó un Ferrari al sistema.");
            }

            dao.agregar(v);
        }
    }

    /** Actualiza vehículo; incluye validación de existencia */
    public void actualizar(Vehiculo v) throws SQLException, BusinessException {
        try (Connection con = ds.getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);

            if (dao.buscarPorId(v.getId()) == null) {
                throw new BusinessException("El vehículo que intenta actualizar no existe.");
            }

            dao.actualizar(v);
        }
    }

    /** Elimina vehículo con regla de propietario */
    public void eliminar(int id) throws SQLException, BusinessException {
        try (Connection con = ds.getConnection()) {
            VehiculoDAO dao = new VehiculoDAO(con);
            Vehiculo v = dao.buscarPorId(id);

            if (v == null) {
                throw new BusinessException("El vehículo no existe.");
            }

            // Regla: no eliminar si el propietario es Administrador
            if ("Administrador".equalsIgnoreCase(v.getPropietario())) {
                throw new BusinessException("No se puede eliminar un vehículo del propietario Administrador.");
            }

            dao.eliminar(id);
        }
    }
}


