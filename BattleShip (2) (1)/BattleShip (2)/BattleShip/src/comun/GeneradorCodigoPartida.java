/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package comun;

/**
 *
 * @author DELL
 */
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class GeneradorCodigoPartida {

    private static final Set<String> codigosUsados = new HashSet<>();
    private static final Random random = new Random();

    public static synchronized String generarCodigo() {
        String codigo;

        do {
            int numero = random.nextInt(900000) + 100000; // rango: 100000 - 999999
            codigo = String.valueOf(numero);
        } while (codigosUsados.contains(codigo));

        codigosUsados.add(codigo);
        return codigo;
    }
}

