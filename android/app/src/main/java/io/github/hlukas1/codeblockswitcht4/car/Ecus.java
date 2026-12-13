package io.github.hlukas1.codeblockswitcht4.car;

/** Steuergeräte wie in WebPages.h (ECU_JS). */
final class Ecus {

    static final String ALL = "ALL";
    static final String[][] LIST = {
            {"01", "Motorelektronik"}, {"03", "Bremse"}, {"08", "Climatronic"},
            {"15", "Airbag"}, {"17", "Kombiinstrument"}, {"19", "Gateway"}
    };

    private Ecus() {
    }

    static String name(String address) {
        if (ALL.equals(address)) return "Alle Steuergeräte";
        for (String[] e : LIST) if (e[0].equals(address)) return e[1];
        return "Adresse " + address;
    }

    static String label(String address) {
        return ALL.equals(address) ? name(address) : address + " · " + name(address);
    }
}
