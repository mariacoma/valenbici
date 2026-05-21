package es.gva.edu.iesjuandegaray.bicis;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;

public class ValenbiciApi {

    private static final String API_URL =
        "https://geoportal.valencia.es/server/rest/services/OPENDATA/Trafico/MapServer/228/query"
        + "?where=1%3D1"
        + "&outFields=*"
        + "&returnGeometry=true"
        + "&f=json";

    public static void main(String[] args) {

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            HttpGet request = new HttpGet(API_URL);

            HttpResponse response = httpClient.execute(request);

            HttpEntity entity = response.getEntity();

            if (entity != null) {

                String result = EntityUtils.toString(entity);

                JSONObject jsonObject = new JSONObject(result);

                JSONArray features = jsonObject.getJSONArray("features");

                System.out.println("Número de estaciones: " + features.length());
                System.out.println();

                for (int i = 0; i < features.length(); i++) {

                    JSONObject estacion = features.getJSONObject(i);

                    JSONObject attributes =
                        estacion.getJSONObject("attributes");

                    // CAMPOS DE LA NUEVA API
                    String nombreEstacion =
                        attributes.optString("address", "Sin nombre");

                    int bicicletasDisponibles =
                        attributes.optInt("available", -1);

                    int espaciosDisponibles =
                        attributes.optInt("free", -1);

                    System.out.println("Estación: " + nombreEstacion);

                    System.out.println(
                        "Bicicletas disponibles: "
                        + bicicletasDisponibles
                    );

                    System.out.println(
                        "Espacios libres: "
                        + espaciosDisponibles
                    );

                    System.out.println("-----------------------------------");
                }
            }

        } catch (IOException e) {

            System.out.println("Error en la petición HTTP:");
            e.printStackTrace();

        } catch (Exception e) {

            System.out.println("Error procesando JSON:");
            e.printStackTrace();
        }
    }
}