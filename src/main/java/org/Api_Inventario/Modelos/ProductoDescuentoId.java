package org.Api_Inventario.Modelos;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDescuentoId implements Serializable {

    private Integer idProducto;
    private Integer idDescuento;

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof ProductoDescuentoId otro)) return false;

        return Objects.equals(idProducto, otro.idProducto)
                && Objects.equals(idDescuento, otro.idDescuento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProducto, idDescuento);
    }
}