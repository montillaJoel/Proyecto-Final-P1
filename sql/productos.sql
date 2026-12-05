USE almacenitlafinal;

CREATE TABLE IF NOT EXISTS productos (
    idProducto INT NOT NULL AUTO_INCREMENT,
    NombreProducto VARCHAR(140) NOT NULL,
    MarcaProducto VARCHAR(140) NOT NULL,
    CategoriaProducto VARCHAR(140) NOT NULL,
    PrecioProducto DECIMAL(10,2) NOT NULL,
    StockProducto INT NOT NULL,
    PRIMARY KEY (idProducto)
);

DESCRIBE productos;