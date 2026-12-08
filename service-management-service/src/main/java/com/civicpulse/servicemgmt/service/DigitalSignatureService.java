package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.config.AppProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class DigitalSignatureService {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public DigitalSignatureService(AppProperties props) throws GeneralSecurityException, IOException {
        AppProperties.Signing s = props.signing();
        char[] password = s.keystorePassword().toCharArray();
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(Path.of(s.keystorePath()))) {
            keyStore.load(in, password);
        }
        this.privateKey = (PrivateKey) keyStore.getKey(s.keyAlias(), password);
        this.publicKey = keyStore.getCertificate(s.keyAlias()).getPublicKey();
    }

    /** Returns a Base64 text signature of the given bytes. */
    public String sign(byte[] data) {
        try {
            Signature signer = Signature.getInstance("SHA256withRSA");
            signer.initSign(privateKey);
            signer.update(data);
            return Base64.getEncoder().encodeToString(signer.sign());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Signing failed", e);
        }
    }

    /** true only if 'data' is exactly what was signed. */
    public boolean verify(byte[] data, String base64Signature) {
        try {
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(data);
            return verifier.verify(Base64.getDecoder().decode(base64Signature));
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    public static String sha256Hex(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}