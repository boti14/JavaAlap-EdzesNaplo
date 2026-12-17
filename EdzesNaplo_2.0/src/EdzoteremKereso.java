import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EdzoteremKereso {
    private static final String[] OVERPASS_URLS = {
            "https://overpass.kumi.systems/api/interpreter",
            "https://lz4.overpass-api.de/api/interpreter",
            "https://overpass-api.de/api/interpreter"
    };
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";

    private final HttpClient httpClient;

    public EdzoteremKereso() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public static class EdzoteremTalalat {
        private final String nev;
        private final String cim;
        private final double lat;
        private final double lon;

        public EdzoteremTalalat(String nev, String cim, double lat, double lon) {
            this.nev = nev;
            this.cim = cim;
            this.lat = lat;
            this.lon = lon;
        }

        public String getNev() {
            return nev;
        }

        public String getCim() {
            return cim;
        }

        public double getLat() {
            return lat;
        }

        public double getLon() {
            return lon;
        }

        public String osmUrl() {
            return String.format(
                    Locale.US,
                    "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=16/%.6f/%.6f",
                    lat, lon, lat, lon
            );
        }

        @Override
        public String toString() {
            String megjelenitettNev = (nev == null || nev.trim().isEmpty()) ? "(Névtelen edzőterem)" : nev.trim();
            String megjelenitettCim = (cim == null || cim.trim().isEmpty()) ? "" : " - " + cim.trim();
            return megjelenitettNev + megjelenitettCim + String.format(Locale.US, " [%.5f, %.5f]", lat, lon);
        }
    }

    public static String bongeszoKeresesUrl(String varos) {
        String tisztitott = (varos == null) ? "" : varos.trim();
        String query = tisztitott.isEmpty() ? "gym" : "gym " + tisztitott;
        return "https://www.openstreetmap.org/search?query=" + encode(query);
    }

    public List<EdzoteremTalalat> keresesVarosAlapjan(String varos, int sugarMeter) throws Exception {
        String tisztitottVaros = (varos == null) ? "" : varos.trim();
        if (tisztitottVaros.isEmpty()) {
            throw new IllegalArgumentException("Add meg a település nevét!");
        }

        double[] kozepPont = geokodoljVarost(tisztitottVaros);
        if (kozepPont == null) {
            throw new IllegalArgumentException("Nem található ilyen település: " + tisztitottVaros);
        }

        double lat = kozepPont[0];
        double lon = kozepPont[1];
        System.out.println("[DEBUG] Település: " + tisztitottVaros + " -> lat=" + lat + ", lon=" + lon);

        String query = "[out:json][timeout:10];("
                + "nwr[\"amenity\"=\"gym\"](around:" + sugarMeter + "," + formatCoord(lat) + "," + formatCoord(lon) + ");"
                + "nwr[\"leisure\"=\"fitness_centre\"](around:" + sugarMeter + "," + formatCoord(lat) + "," + formatCoord(lon) + ");"
                + "nwr[\"sport\"=\"fitness\"](around:" + sugarMeter + "," + formatCoord(lat) + "," + formatCoord(lon) + ");"
                + "nwr[\"leisure\"=\"sports_centre\"][\"sport\"~\"fitness|gym\",i](around:" + sugarMeter + "," + formatCoord(lat) + "," + formatCoord(lon) + ");"
                + ");out center tags;";

        String utolsoHiba = "";
        for (String url : OVERPASS_URLS) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                        .header("User-Agent", "EdzesNaplozoSwingApp/1.0")
                        .POST(HttpRequest.BodyPublishers.ofString("data=" + encode(query)))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    String body = response.body();
                    System.out.println("[DEBUG] Overpass OK (" + url + "), hossz=" + body.length());
                    List<EdzoteremTalalat> talalatok = parseTalalatok(body);
                    if (talalatok.isEmpty()) {
                        System.out.println("[DEBUG] Üres válasz body: " + body);
                    }
                    System.out.println("[DEBUG] Találatok száma: " + talalatok.size());
                    return talalatok;
                }

                utolsoHiba = "HTTP " + response.statusCode() + " (" + url + ")";
                System.out.println("[DEBUG] Végpont hiba: " + utolsoHiba);
            } catch (Exception ex) {
                utolsoHiba = ex.getMessage() + " (" + url + ")";
                System.out.println("[DEBUG] Kivétel: " + utolsoHiba);
            }
        }

        throw new RuntimeException("Az Overpass szerverek átmenetileg nem elérhetők (" + utolsoHiba + ").");
    }

    private double[] geokodoljVarost(String varos) throws Exception {
        String url = NOMINATIM_URL + "?q=" + encode(varos) + "&format=json&limit=1";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "EdzesNaplozoSwingApp/1.0")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Geokódolási HTTP hiba: " + response.statusCode());
        }

        String body = response.body();
        Matcher latMatcher = Pattern.compile("\"lat\"\\s*:\\s*\"([^\"]+)\"").matcher(body);
        Matcher lonMatcher = Pattern.compile("\"lon\"\\s*:\\s*\"([^\"]+)\"").matcher(body);

        if (latMatcher.find() && lonMatcher.find()) {
            return new double[]{
                    Double.parseDouble(latMatcher.group(1)),
                    Double.parseDouble(lonMatcher.group(1))
            };
        }
        return null;
    }

    private List<EdzoteremTalalat> parseTalalatok(String json) {
        List<EdzoteremTalalat> lista = new ArrayList<>();
        for (String elem : kinyerJsonObjektumokat(json)) {
            if (!elem.contains("\"tags\"")) {
                continue;
            }

            Double lat = szamKinyerese(elem, "\"lat\"\\s*:\\s*([-+]?[0-9]+(?:\\.[0-9]+)?)");
            Double lon = szamKinyerese(elem, "\"lon\"\\s*:\\s*([-+]?[0-9]+(?:\\.[0-9]+)?)");

            if (lat == null || lon == null) {
                Matcher centerMatcher = Pattern.compile(
                        "\"center\"\\s*:\\s*\\{\\s*\"lat\"\\s*:\\s*([-+]?[0-9]+(?:\\.[0-9]+)?)\\s*,\\s*\"lon\"\\s*:\\s*([-+]?[0-9]+(?:\\.[0-9]+)?)"
                ).matcher(elem);
                if (centerMatcher.find()) {
                    lat = Double.parseDouble(centerMatcher.group(1));
                    lon = Double.parseDouble(centerMatcher.group(2));
                }
            }

            if (lat == null || lon == null) {
                continue;
            }

            String nev = szovegKinyerese(elem, "\"name\"\\s*:\\s*\"([^\"]*)\"");
            String utca = szovegKinyerese(elem, "\"addr:street\"\\s*:\\s*\"([^\"]*)\"");
            String hazszam = szovegKinyerese(elem, "\"addr:housenumber\"\\s*:\\s*\"([^\"]*)\"");
            String cim = (utca + " " + hazszam).trim();

            lista.add(new EdzoteremTalalat(nev, cim, lat, lon));
        }

        return lista;
    }

    private List<String> kinyerJsonObjektumokat(String json) {
        List<String> objektumok = new ArrayList<>();
        int melyseg = 0;
        int start = -1;
        boolean idezojelben = false;
        boolean escape = false;

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escape) {
                escape = false;
                continue;
            }
            if (c == '\\' && idezojelben) {
                escape = true;
                continue;
            }
            if (c == '"') {
                idezojelben = !idezojelben;
                continue;
            }
            if (idezojelben) {
                continue;
            }

            if (c == '{') {
                if (melyseg == 0) {
                    start = i;
                }
                melyseg++;
            } else if (c == '}') {
                melyseg--;
                if (melyseg == 0 && start != -1) {
                    objektumok.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objektumok;
    }

    private Double szamKinyerese(String szoveg, String minta) {
        Matcher m = Pattern.compile(minta).matcher(szoveg);
        return m.find() ? Double.parseDouble(m.group(1)) : null;
    }

    private String szovegKinyerese(String szoveg, String minta) {
        Matcher m = Pattern.compile(minta).matcher(szoveg);
        return m.find() ? m.group(1) : "";
    }

    private String formatCoord(double ertek) {
        return String.format(Locale.US, "%.6f", ertek);
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}