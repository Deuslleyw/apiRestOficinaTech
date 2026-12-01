package com.deusleyDev.apiOficina.util;

import java.util.Locale;

public class NormalizarEmail {


    public static String normalizarEmail(String email){
        return email.toLowerCase(Locale.ROOT);
    }
}
