package ma.emsi.lahlou.tp2.outil.meteo;

/**
 * Teste directement la méthode isPluiePrevue de MeteoTool, sans LLM.
 * Ville choisie : Rabat (latitude 34.02, longitude -6.84).
 */
public class TestMeteo {

    public static void main(String[] args) {
        MeteoTool meteo = new MeteoTool();
        double latitude = 34.02;
        double longitude = -6.84;
        System.out.println("Rabat, pluie prévue aujourd'hui (1 jour) ? "
                + meteo.isPluiePrevue(latitude, longitude, 0, 1));
        System.out.println("Rabat, pluie prévue à partir de demain pendant 3 jours ? "
                + meteo.isPluiePrevue(latitude, longitude, 1, 3));
        System.out.println("Rabat, pluie prévue pendant les 7 prochains jours ? "
                + meteo.isPluiePrevue(latitude, longitude, 0, 7));
    }
}
