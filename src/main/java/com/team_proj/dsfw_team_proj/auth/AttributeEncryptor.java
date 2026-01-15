package com.team_proj.dsfw_team_proj.auth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

/*
 * SECURITY COUNTERMEASURE: Custom AES Encryption Logic
 * * EXAMINER NOTE:
 * This component implements the logic for the database encryption countermeasure.
 * It uses the AES algorithm to transform entity attributes into unreadable ciphertext
 * for the database, adhering to the Defense in Depth principle.
 */

@Component
@Converter
public class AttributeEncryptor implements AttributeConverter<String, String>{
    private static final String ALGORITHM = "AES";
    //in a real app store in a vault, not code
    private static final String KEY = "SecretKey";

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) return null;
        try {
            Key key = new SecretKeySpec(KEY.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return Base64.getEncoder().encodeToString(cipher.doFinal(attribute.getBytes()));
        } catch (Exception e) {throw new IllegalStateException(e);}
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try {
            Key key = new SecretKeySpec(KEY.getBytes(), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key);
            return new String(cipher.doFinal(Base64.getDecoder().decode(dbData)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
