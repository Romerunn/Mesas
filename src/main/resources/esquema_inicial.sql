-- Tabla de Mesas
CREATE TABLE IF NOT EXISTS mesas (
    id_mesa INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    tipo TEXT NOT NULL,          -- 'Pool', 'Tres Bandas', 'Libre', 'Ping Pong'
    tarifa_base REAL NOT NULL,   -- Tarifa diurna por hora
    tarifa_noche REAL NOT NULL,  -- Tarifa nocturna por hora (Calculada por porcentaje)
    posicion_x REAL DEFAULT 0.0,
    posicion_y REAL DEFAULT 0.0
);

-- Tabla de Productos (Catálogo)
CREATE TABLE IF NOT EXISTS productos (
    id_producto INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    precio REAL NOT NULL,
    ruta_imagen TEXT
);

-- Tabla de Sesiones
CREATE TABLE IF NOT EXISTS sesiones (
    id_sesion INTEGER PRIMARY KEY AUTOINCREMENT,
    id_mesa INTEGER NOT NULL,
    hora_inicio TEXT NOT NULL,
    hora_fin TEXT,
    hora_ultimo_cambio TEXT NOT NULL,
    segundos_jugados INTEGER DEFAULT 0,
    estado TEXT NOT NULL DEFAULT 'ACTIVA', -- 'ACTIVA', 'PAUSADA', 'FINALIZADA'
    total_tiempo_cobrado REAL DEFAULT 0.0,
    gran_total REAL DEFAULT 0.0,
    FOREIGN KEY(id_mesa) REFERENCES mesas(id_mesa) ON DELETE CASCADE
);

-- Tabla de Consumos por Sesión
CREATE TABLE IF NOT EXISTS consumos_sesion (
    id_consumo INTEGER PRIMARY KEY AUTOINCREMENT,
    id_sesion INTEGER NOT NULL,
    id_producto INTEGER NOT NULL,
    cantidad INTEGER NOT NULL,
    subtotal REAL NOT NULL,
    FOREIGN KEY(id_sesion) REFERENCES sesiones(id_sesion) ON DELETE CASCADE,
    FOREIGN KEY(id_producto) REFERENCES productos(id_producto) ON DELETE CASCADE
);

-- Tabla de Configuración de la App
CREATE TABLE IF NOT EXISTS configuracion (
    clave TEXT PRIMARY KEY,
    valor TEXT NOT NULL
);

-- Insertar configuraciones por defecto si no existen
INSERT OR IGNORE INTO configuracion (clave, valor) VALUES ('nombre_administrador', 'Administrador');
INSERT OR IGNORE INTO configuracion (clave, valor) VALUES ('modo_oscuro', 'false');
INSERT OR IGNORE INTO configuracion (clave, valor) VALUES ('porcentaje_tarifa_noche', '20');
