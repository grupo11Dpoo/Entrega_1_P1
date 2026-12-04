package clubDeportivoSeneca.gui.graficas;

// para mostrar los numeros de las graficas, sin decimales o con dcimales.
public class Formato {

    public static String numero(double valor) {
        if (valor == Math.floor(valor)) {
            return String.valueOf((long) valor);
        }
        return String.format("%.2f", valor);
    }
}
