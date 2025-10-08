/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.garaje.exception;

/**
 * Excepción de negocio para reglas de validación.
 * Se usa en la capa de fachada (Facade) cuando una regla se incumple.
 */
public class BusinessException extends Exception {
    public BusinessException(String mensaje) {
        super(mensaje);
    }
}

