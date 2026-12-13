DROP DATABASE IF EXISTS optica_vision_clara;

CREATE DATABASE optica_vision_clara
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE optica_vision_clara;

CREATE TABLE cliente (
                         rut VARCHAR(15) PRIMARY KEY,
                         nombre VARCHAR(60) NOT NULL,
                         apellido_p VARCHAR(60) NOT NULL,
                         apellido_m VARCHAR(60) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,
                         prevision VARCHAR(20) NOT NULL
);

CREATE TABLE venta_lente (
                             codigo_venta VARCHAR(6) PRIMARY KEY,
                             tipo_lente VARCHAR(10) NOT NULL,
                             marca VARCHAR(30) NOT NULL,
                             fecha_venta DATE NOT NULL,
                             precio_armazon INT NOT NULL,
                             estado VARCHAR(25) NOT NULL,
                             rut_cliente VARCHAR(15) NOT NULL,
                             CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente)
                                 REFERENCES cliente(rut)
                                 ON UPDATE CASCADE
                                 ON DELETE RESTRICT
);

CREATE TABLE lente_optico (
                              codigo_venta VARCHAR(6) PRIMARY KEY,
                              graduacion_esferica DECIMAL(4,2) NOT NULL,
                              tipo_enfoque VARCHAR(20) NOT NULL,
                              tratamientos VARCHAR(100),
                              CONSTRAINT fk_optico_venta FOREIGN KEY (codigo_venta)
                                  REFERENCES venta_lente(codigo_venta)
                                  ON UPDATE CASCADE
                                  ON DELETE CASCADE
);

CREATE TABLE lente_sol (
                           codigo_venta VARCHAR(6) PRIMARY KEY,
                           tratamientos VARCHAR(150),
                           con_graduacion_medica BOOLEAN NOT NULL,
                           tinte_cristal VARCHAR(20) NULL,
                           graduacion_esferica DECIMAL(4,2) NULL,
                           tipo_enfoque VARCHAR(20) NULL,
                           CONSTRAINT fk_sol_venta FOREIGN KEY (codigo_venta)
                               REFERENCES venta_lente(codigo_venta)
                               ON UPDATE CASCADE
                               ON DELETE CASCADE
);