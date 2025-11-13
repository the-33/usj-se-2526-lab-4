package valueObjects;

import java.util.Arrays;
import java.util.Locale;

/**
 * Common street types used in English-speaking countries.
 * Based on USPS and Royal Mail naming standards.
 */
public enum StreetType
{
    STREET("St."),
    AVENUE("Ave."),
    ROAD("Rd."),
    BOULEVARD("Blvd."),
    LANE("Ln."),
    DRIVE("Dr."),
    WAY("Way"),
    COURT("Ct."),
    PLACE("Pl."),
    SQUARE("Sq."),
    TERRACE("Ter."),
    CRESCENT("Cres."),
    ALLEY("Aly."),
    PARKWAY("Pkwy."),
    HIGHWAY("Hwy."),
    EXPRESSWAY("Expy."),
    FREEWAY("Fwy."),
    CIRCLE("Cir."),
    LOOP("Loop"),
    TRAIL("Trl."),
    PATH("Path"),
    WALK("Walk"),
    GARDENS("Gdns."),
    CLOSE("Cl."),
    PARADE("Pde."),
    ROW("Row"),
    RISE("Rise"),
    VIEW("View"),
    VISTA("Vista"),
    HILL("Hill"),
    VALLEY("Vly."),
    MOUNT("Mt."),
    BRIDGE("Brg."),
    CROSSING("Xing"),
    CAUSEWAY("Cswy."),
    DRIVEWAY("Drwy."),
    FRONTAGE("Frtg."),
    PROMENADE("Prom."),
    QUAY("Quay"),
    GATE("Gate"),
    PARK("Park"),
    MEWS("Mews"),
    ESTATE("Est."),
    GROVE("Grv."),
    GREEN("Grn."),
    MEADOWS("Mdws."),
    RIDGE("Rdg."),
    GLEN("Glen"),
    SPRINGS("Spgs."),
    RIVER("Riv."),
    POINT("Pt."),
    BLUFF("Blf."),
    FALLS("Fls."),
    CANYON("Cyn."),
    HARBOR("Hbr."),
    SHORES("Shr."),
    ISLAND("Is."),
    LANDING("Lndg."),
    PLAZA("Plz."),
    MARKET("Mkt."),
    GARDEN("Gdn."),
    MANOR("Mnr."),
    ESTATES("Ests."),
    TRACK("Trk."),
    TURNPIKE("Tpke."),
    CENTER("Ctr."),
    EXTENSION("Ext."),
    HEIGHTS("Hts."),
    WOODS("Wds."),
    FOREST("Frst."),
    FIELD("Fld."),
    COVE("Cv."),
    POINTS("Pts."),
    RIDGEWAY("Rdwy."),
    TOWER("Twr."),
    COURTYARD("Ctyd."),
    OUTLOOK("Otlk."),
    STATION("Sta."),
    DEPOT("Dpt."),
    RUN("Run"),
    SUMMIT("Smt."),
    SHOAL("Shl."),
    PASS("Pass"),
    RANGE("Rng."),
    GATEWAY("Gtwy."),
    GLADE("Glde."),
    PARKLAND("Pkl."),
    BROOK("Brk."),
    CROSSROAD("Xrd."),
    TURN("Trn.");

    public final String abbreviation;

    private StreetType(String abbreviation)
    {
        this.abbreviation = abbreviation;
    }

    public static StreetType fromString(String text) throws IllegalArgumentException
    {
        if (text == null || text.isBlank()) return null;
        String normalized = normalize(text);
        var type = Arrays.stream(values())
                .filter(t -> normalize(t.name()).equals(normalized)
                        || normalize(t.abbreviation).equals(normalized))
                .findFirst()
                .orElse(null);
        if (type != null) 
            return type;
        else
            throw new IllegalArgumentException("Invalid street type");
    }

    private static String normalize(String s)
    {
        return s.toLowerCase(Locale.ROOT)
                .replace(".", "")
                .replace("/", "")
                .replace("-", "")
                .trim();
    }
}
