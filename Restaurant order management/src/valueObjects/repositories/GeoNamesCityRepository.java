package valueObjects.repositories;

import valueObjects.City;
import valueObjects.Country;
import valueObjects.Region;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;

public final class GeoNamesCityRepository implements City.CityRepository {

    private final Map<String, Admin1> admin1ByKey = new HashMap<>();
    private final Map<String, Map<String, City.CityRecord>> citiesByCountryAdmin1 = new HashMap<>();

    public GeoNamesCityRepository(Path admin1CodesAscii, Path cities) throws IOException {
        loadAdmin1(admin1CodesAscii);
        loadCities(cities);
    }

    @Override
    public Optional<City.CityRecord> findByName(Country country, Region region, String name) {
        if (country == null || region == null || name == null || name.isBlank()) {
            return Optional.empty();
        }

        String admin1Code = resolveAdmin1CodeForRegion(country.code, region);

        String bucketKey = bucket(country.code, admin1Code);
        Map<String, City.CityRecord> bucket = citiesByCountryAdmin1.get(bucketKey);
        if (bucket == null) return Optional.empty();

        String norm = normalize(name);
        City.CityRecord rec = bucket.get(norm);
        if (rec != null) return Optional.of(rec);

        return Optional.empty();
    }

    private void loadAdmin1(Path file) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\t");
                if (parts.length < 4) continue;
                String code = parts[0].trim();
                String name = parts[1].trim();
                String asciiName = parts[2].trim();
                String geonameId = parts[3].trim();

                String[] split = code.split("\\.");
                if (split.length != 2) continue;
                String country = split[0].toUpperCase(Locale.ROOT);
                String admin1 = split[1];

                admin1ByKey.put(bucket(country, admin1),
                        new Admin1(code, name, asciiName, geonameId));
            }
        }
    }

    private void loadCities(Path file) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split("\t");
                if (p.length < 19) continue;

                String country = safe(p, 8);
                String admin1  = safe(p, 10);
                String name    = safe(p, 1);
                String ascii   = safe(p, 2);
                String latStr  = safe(p, 4);
                String lonStr  = safe(p, 5);

                if (country.isEmpty() || admin1.isEmpty() || name.isEmpty()) continue;

                double lat = parseDouble(latStr, 0);
                double lon = parseDouble(lonStr, 0);

                City.CityRecord rec = new City.CityRecord(name, lat, lon, parseLong(safe(p, 0), null));

                String bucketKey = bucket(country, admin1);
                citiesByCountryAdmin1
                        .computeIfAbsent(bucketKey, k -> new HashMap<>())
                        .put(normalize(name), rec);

                if (!ascii.isEmpty() && !ascii.equalsIgnoreCase(name)) {
                    citiesByCountryAdmin1.get(bucketKey).put(normalize(ascii), rec);
                }
            }
        }
    }

    private static String bucket(String country, String admin1) {
        return country.toUpperCase(Locale.ROOT) + "|" + admin1.toUpperCase(Locale.ROOT);
    }

    private static String normalize(String s) {
        String t = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return t.toLowerCase(Locale.ROOT).trim();
    }

    private static String safe(String[] arr, int idx) {
        return (idx >= 0 && idx < arr.length && arr[idx] != null) ? arr[idx].trim() : "";
    }

    private static double parseDouble(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private static Long parseLong(String s, Long def) {
        try { return Long.parseLong(s); } catch (Exception e) { return def; }
    }

    private String resolveAdmin1CodeForRegion(String countryISO2, Region region) {
        String targetName = normalize(region.name != null ? region.name : "");
        if (!targetName.isEmpty()) {
            String prefix = countryISO2.toUpperCase(Locale.ROOT) + "|";
            for (Map.Entry<String, Admin1> e : admin1ByKey.entrySet()) {
                if (!e.getKey().startsWith(prefix)) continue;
                Admin1 a1 = e.getValue();
                String n1 = normalize(a1.name);
                String n2 = normalize(a1.asciiName);
                if (targetName.equals(n1) || targetName.equals(n2)) {
                    return e.getKey().substring(prefix.length());
                }
            }
        }

        if (region.code != null) {
            String suffix = region.code.contains("-")
                    ? region.code.substring(region.code.indexOf('-') + 1)
                    : region.code;
            String prefix = countryISO2.toUpperCase(Locale.ROOT) + "|";
            for (Map.Entry<String, Admin1> e : admin1ByKey.entrySet()) {
                if (!e.getKey().startsWith(prefix)) continue;
                String admin1 = e.getKey().substring(prefix.length());
                if (admin1.equalsIgnoreCase(suffix)) {
                    return admin1;
                }
            }
        }

        throw new IllegalArgumentException("No admin1 match for Region " + region + " in country " + countryISO2);
    }

    private static final class Admin1 {
        //final String code;
        final String name;
        final String asciiName;
        //final String geonameId;
        Admin1(String code, String name, String asciiName, String geonameId) {
            //this.code = code; 
            this.name = name; this.asciiName = asciiName; 
            //this.geonameId = geonameId;
        }
    }
}
