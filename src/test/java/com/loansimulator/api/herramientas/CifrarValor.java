package com.loansimulator.api.herramientas;

import org.springframework.cloud.context.encrypt.EncryptorFactory;

/**
 * Cifra un valor para pegarlo en la configuración con el prefijo {cipher}.
 * Lee la llave de la variable de entorno ENCRYPT_KEY.
 */
public class CifrarValor {

    /** Valor por defecto de encrypt.salt en Spring Cloud. */
    private static final String SALT = "deadbeef";

    public static void main(String[] args) {
        String llave = System.getenv("ENCRYPT_KEY");
        if (llave == null || llave.isBlank() || args.length != 1) {
            System.err.println("Uso: define ENCRYPT_KEY y pasa un solo valor a cifrar.");
            System.exit(1);
        }
        System.out.println("{cipher}" + new EncryptorFactory(SALT).create(llave).encrypt(args[0]));
    }
}
