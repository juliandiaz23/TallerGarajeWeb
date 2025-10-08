/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.garaje.controller;

import com.garaje.exception.BusinessException;
import com.garaje.facade.VehiculoFacade;
import com.garaje.model.Vehiculo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Controlador web para la gestión de vehículos.
 * Recibe peticiones HTTP y las traduce en operaciones CRUD.
 * Muestra mensajes claros en caso de errores de negocio.
 */
@WebServlet("/vehiculos")
public class VehiculoServlet extends HttpServlet {

    private VehiculoFacade vehiculoFacade;

    @Override
    public void init() throws ServletException {
        try {
            // Busca la fachada vía JNDI
            InitialContext ctx = new InitialContext();
            vehiculoFacade = (VehiculoFacade) ctx.lookup("java:module/VehiculoFacade");
        } catch (NamingException e) {
            throw new ServletException("Error inicializando VehiculoFacade: " + e.getMessage(), e);
        }
    }

    /** Maneja las peticiones GET → listar vehículos */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            List<Vehiculo> lista = vehiculoFacade.listar();

            out.println("<h2>Lista de Vehículos</h2>");
            for (Vehiculo v : lista) {
                out.println("<p>" + v.getPlaca() + " - " + v.getMarca() + " - " + v.getPropietario() + "</p>");
            }
        } catch (SQLException e) {
            request.setAttribute("mensajeError", "Error técnico al listar vehículos.");
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }

    /** Maneja las peticiones POST → agregar vehículo */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String placa = request.getParameter("placa");
        String marca = request.getParameter("marca");
        String modelo = request.getParameter("modelo");
        String color = request.getParameter("color");
        String propietario = request.getParameter("propietario");

        Vehiculo v = new Vehiculo(0, placa, marca, modelo, color, propietario);

        try {
            vehiculoFacade.agregar(v);
            request.setAttribute("mensaje", "Vehículo agregado correctamente.");
            request.getRequestDispatcher("exito.jsp").forward(request, response);

        } catch (BusinessException be) {
            // Error de negocio → mensaje amigable
            request.setAttribute("mensajeError", be.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);

        } catch (SQLException e) {
            // Error técnico → mensaje genérico
            request.setAttribute("mensajeError", "Error en base de datos al agregar vehículo.");
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }
}
