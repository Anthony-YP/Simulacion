package LCG.Models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Empareja experimentos por (configuración, N) y construye las filas de comparación. */
public final class ComparadorImplementaciones {

    public List<FilaComparacion> comparar(List<RegistroResultado> java, List<RegistroResultado> python) {
        Map<String, RegistroResultado> porClave = new HashMap<>();
        for (RegistroResultado r : python) {
            porClave.put(clave(r), r);
        }
        List<FilaComparacion> filas = new ArrayList<>();
        for (RegistroResultado r : java) {
            RegistroResultado otro = porClave.get(clave(r));
            if (otro != null) filas.add(new FilaComparacion(r, otro));
        }
        return filas;
    }

    private static String clave(RegistroResultado r) {
        return r.configuracion() + "#" + r.n();
    }
}
