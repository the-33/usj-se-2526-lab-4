package valueObjects.repositories;

import valueObjects.Country;
import valueObjects.Region;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class Admin1CodesRegionRepository implements Region.RegionRepository {

    private final Map<String, Region.RegionRecord> byCode = new HashMap<>();
    private final Map<String, Region.RegionRecord> byName = new HashMap<>();

    public Admin1CodesRegionRepository(Path file) {
        try {
            load(file);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load admin1CodesASCII from " + file, e);
        }
    }

    private void load(Path file) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split("\t");
                if (parts.length < 4) continue;

                String fullCode = parts[0].trim();   // e.g. "ES.52"
                String name = parts[1].trim();       // "Aragon" or "Aragón"
                String asciiName = parts[2].trim();  // "Aragon"

                String[] ccParts = fullCode.split("\\.");
                if (ccParts.length != 2) continue;

                String countryIso = ccParts[0].toUpperCase(Locale.ROOT);
                String admin1 = ccParts[1].toUpperCase(Locale.ROOT);

                String isoLike = countryIso + "-" + admin1;
                Region.RegionRecord rec = new Region.RegionRecord(isoLike, name);

                String keyShort = key(countryIso, admin1);       // ES|52
                String keyIso = key(countryIso, isoLike);        // ES|ES-52
                byCode.put(keyShort, rec);
                byCode.put(keyIso, rec);

                String normName = normalize(name);
                String normAscii = normalize(asciiName);

                if (!normName.isEmpty()) {
                    byName.put(keyName(countryIso, normName), rec);
                }
                if (!normAscii.isEmpty()) {
                    byName.put(keyName(countryIso, normAscii), rec);
                }
            }
        }
    }

    private static String key(String countryIso, String code) {
        return countryIso.toUpperCase(Locale.ROOT) + "|" + code.toUpperCase(Locale.ROOT);
    }

    private static String keyName(String countryIso, String normName) {
        return countryIso.toUpperCase(Locale.ROOT) + "|" + normName;
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public Optional<Region.RegionRecord> findByCode(Country country, String code) {
        if (country == null || code == null || code.isBlank()) return Optional.empty();
        String trimmed = code.trim().toUpperCase(Locale.ROOT);

        String k1 = key(country.code, trimmed);
        Region.RegionRecord rec = byCode.get(k1);
        if (rec != null) return Optional.of(rec);

        String isoLike = country.code.toUpperCase(Locale.ROOT) + "-" + trimmed;
        String k2 = key(country.code, isoLike);
        rec = byCode.get(k2);
        return Optional.ofNullable(rec);
    }

    @Override
    public Optional<Region.RegionRecord> findByName(Country country, String name) {
        if (country == null || name == null || name.isBlank()) return Optional.empty();
        String norm = normalize(name);
        Region.RegionRecord rec = byName.get(keyName(country.code, norm));
        return Optional.ofNullable(rec);
    }
}
