package valueObjects;

import java.util.Optional;

import valueObjects.repositories.GeoNamesCityRepository;

import java.io.IOException;
import java.nio.file.Path;

public final class City 
{
    public final String name;
    public final Region region;
    public final Country country;

    private static final CityRepository defaultRepo;

    static
    {
        try{
            defaultRepo = new GeoNamesCityRepository(
        Path.of("data/geonames/admin1CodesASCII.txt"), 
        Path.of("data/geonames/cities500.txt"));
        }
        catch (IOException e)
        {
            throw new ExceptionInInitializerError(e);
        }
    }

    private City(String name, Region region, Country country)
    {
        
        this.name = name.trim();
        this.region = region;
        this.country = country;
    }

    public static City fromName(Region region, String cityName) throws IllegalArgumentException
    {
        if (cityName == null || cityName.isBlank()) throw new IllegalArgumentException("city name is required");
        return defaultRepo.findByName(region.country, region, cityName)
                   .map(r -> new City(r.canonicalName, region, region.country))
                   .orElseThrow(() -> new IllegalArgumentException(
                       "Unknown city '" + cityName + "' in region " + region.name + " (" + region.code + "), country " + region.country.code));
    }

    @Override 
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof City)) return false;
        City that = (City) o;
        return name.equalsIgnoreCase(that.name);
    }

    public static final class CityRecord
    {
        public final String canonicalName;
        public final Double latitude;
        public final Double longitude;
        public final Long geonameId;
        public CityRecord(String canonicalName, Double lat, Double lon, Long geonameId) {
            this.canonicalName = canonicalName;
            this.latitude = lat;
            this.longitude = lon;
            this.geonameId = geonameId;
        }
        public CityRecord(String canonicalName) { this(canonicalName, null, null, null); }
    }

    public interface CityRepository
    {
        Optional<CityRecord> findByName(Country country, Region region, String name);
    }
}
