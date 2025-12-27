package com.dhriti.infotech.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class PatientCodeGenerator {

    public static String generate(
            String name,
            LocalDate dob,
            String govtIdNbr
    ) {
        // 1️⃣ First 4 letters of name
        String namePart = name
                .replaceAll("[^a-zA-Z]", "")
                .toUpperCase(Locale.ROOT);

        namePart = namePart.length() >= 4
                ? namePart.substring(0, 4)
                : String.format("%-4s", namePart).replace(' ', 'X');

        // 2️⃣ MMYY from DOB
        String dobPart = dob.format(DateTimeFormatter.ofPattern("MMyy"));

        // 3️⃣ Last 4 chars of Govt ID
        String govtPart = govtIdNbr.length() >= 4
                ? govtIdNbr.substring(govtIdNbr.length() - 4)
                : String.format("%4s", govtIdNbr).replace(' ', '0');

        // 4️⃣ Random 2 digits
        int random = ThreadLocalRandom.current().nextInt(10, 99);

        return namePart + dobPart + govtPart + random;
    }
}

