package com.corpaliv.auth.model;

/**
 * Roles de la plataforma Corpaliv.
 *
 * <ul>
 *   <li>USER: usuario final. Gestiona sus propias solicitudes y donaciones.</li>
 *   <li>GESTOR: personal de vinculacion. Revisa todas las solicitudes y cambia su estado.</li>
 *   <li>AUDITOR: supervision de solo lectura. Consulta solicitudes, historial y donaciones
 *       sin poder modificarlas (cuarto rol).</li>
 *   <li>ADMIN: administracion total. Gestiona usuarios, contenidos y eliminacion de solicitudes.</li>
 * </ul>
 */
public enum Role {
    USER,
    GESTOR,
    AUDITOR,
    ADMIN
}
