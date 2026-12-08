package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.config.AppProperties;
import com.civicpulse.servicemgmt.dto.VerificationResponse;
import com.civicpulse.servicemgmt.entity.*;
import com.civicpulse.servicemgmt.exception.*;
import com.civicpulse.servicemgmt.repository.*;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.nio.file.*;

@Service
@RequiredArgsConstructor
public class CertificateService {
    private final CertificateRepository certificateRepo;
    private final DownloadLogRepository downloadLogRepo;
    private final PdfGeneratorService pdfGenerator;
    private final DigitalSignatureService signatureService;
    private final NumberGenerator numberGenerator;
    private final CurrentUser currentUser;
    private final AppProperties props;

    public Certificate issue(ServiceApplication app) {
        String number = numberGenerator.documentNumberFor(app);
        String signer = props.signing().signerName();
        byte[] pdf = pdfGenerator.build(number, app, signer);
        String hash = DigitalSignatureService.sha256Hex(pdf);
        String signature = signatureService.sign(pdf);

        Path file = props.storageRoot().resolve("certificates").resolve(number + ".pdf");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, pdf);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store certificate " + number, e);
        }

        Certificate c = new Certificate();
        c.setCertificateNumber(number);
        c.setApplication(app);
        c.setIssuedTo(app.getApplicantName());
        c.setServiceType(app.getServiceType());
        c.setPdfPath(file.toString());
        c.setSha256Hash(hash);
        c.setSignature(signature);
        c.setSignedBy(signer);
        return certificateRepo.save(c);
    }

    @Transactional
    public byte[] download(String number, String ipAddress) throws IOException {
        Certificate c = certificateRepo.findByCertificateNumber(number)
            .orElseThrow(() -> new NotFoundException("Certificate " + number));
        if (c.isRevoked()) throw new InvalidStateException("Certificate has been revoked");

        boolean citizenOnly = currentUser.hasRole("CITIZEN") && !currentUser.hasRole("OFFICER");
        if (citizenOnly && !c.getApplication().getCitizenId().equals(currentUser.citizenId())) {
            throw new ForbiddenException("Not your certificate");
        }
        downloadLogRepo.save(new DownloadLog(c.getId(), currentUser.username(), ipAddress));
        c.setDownloadCount(c.getDownloadCount() + 1);
        return Files.readAllBytes(Path.of(c.getPdfPath()));
    }

    @Transactional(readOnly = true)
    public VerificationResponse verify(String number) {
        Certificate c = certificateRepo.findByCertificateNumber(number)
            .orElseThrow(() -> new NotFoundException("Certificate " + number));
        byte[] pdf;
        try {
            pdf = Files.readAllBytes(Path.of(c.getPdfPath()));
        } catch (IOException e) {
            return new VerificationResponse(number, false, c.isRevoked(), c.getIssuedTo(),
                c.getIssuedAt(), "Stored file missing");
        }
        boolean hashOk = DigitalSignatureService.sha256Hex(pdf).equals(c.getSha256Hash());
        boolean sigOk = signatureService.verify(pdf, c.getSignature());
        boolean valid = hashOk && sigOk && !c.isRevoked();
        return new VerificationResponse(number, valid, c.isRevoked(), c.getIssuedTo(),
            c.getIssuedAt(), valid ? "Authentic certificate" : "Tampered or revoked");
    }
}