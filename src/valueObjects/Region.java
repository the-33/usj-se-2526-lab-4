package valueObjects;

import java.nio.file.Path;
import java.util.Optional;

import valueObjects.repositories.Admin1CodesRegionRepository;

public final class Region 
{
    public final String code;
    public final String name;
    public final Country country;

    private static final RegionRepository defaultRepo = new Admin1CodesRegionRepository(Path.of("data/geonames/admin1CodesASCII.txt"));

    private Region(String code, String name, Country country)
    {
        this.code = (code != null && !code.isBlank()) ? code : null;
        this.name = (name != null && !name.isBlank()) ? name : null;
        this.country = country;
    }

    public static Region fromCode(Country country, String code) throws IllegalArgumentException
    {
        if (code == null || code.isBlank())
            throw new IllegalArgumentException("code is required");
        return defaultRepo.findByCode(country, code)
                   .map(r -> new Region(r.code, r.name, country))
                   .orElseThrow(() -> new IllegalArgumentException(
                       "Unknown region code for " + country.code + ": " + code));
    }

    public static Region fromRaw(Country country, String name) throws IllegalArgumentException
    {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("name is required");
        return defaultRepo.findByName(country, name)
                   .map(r -> new Region(r.code, r.name, country))
                   .orElseThrow(() -> new IllegalArgumentException(
                       "Unknown region name for " + country.code + ": " + name));
    }

    @Override 
    public boolean equals(Object o) 
    {
        if (this == o) return true;
        if (!(o instanceof Region)) return false;
        Region other = (Region) o;
        if (code != null && other.code != null) return code.equalsIgnoreCase(other.code);
        return name != null && other.name != null && name.equalsIgnoreCase(other.name);
    }

    public static final class RegionRecord
    {
        public final String code;  // ISO-3166-2
        public final String name;  // display name
        public RegionRecord(String code, String name) {
            this.code = code; this.name = name;
        }
    }
    
    public interface RegionRepository
    {
        Optional<RegionRecord> findByCode(Country country, String iso31662);
        Optional<RegionRecord> findByName(Country country, String name);
    }
}