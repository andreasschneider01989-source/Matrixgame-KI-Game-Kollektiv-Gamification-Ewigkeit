package de.matrixgame.collective;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Objects;

/**
 * A signed, immutable receipt for an evaluator's result.
 *
 * The candidate agent supplies an artifact and evidence hashes. A separate,
 * trusted evaluator signs the score and its provenance. Candidate agents must
 * never receive the evaluator's private key or write permission to the
 * evaluator's rubric, runtime or receipt ledger.
 *
 * This receipt proves that a trusted key signed these exact fields. It does
 * not prove that the evidence is truthful, the rubric is fair, or that the
 * evaluator itself is uncompromised.
 */
public final class EvaluationReceipt {
    public static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    private static final int FORMAT_VERSION = 1;

    private final String runId;
    private final String candidateAgentId;
    private final String evaluatorId;
    private final String rubricVersion;
    private final String artifactSha256;
    private final String evidenceSha256;
    private final double taskScore;
    private final long issuedAtEpochMillis;
    private final byte[] signatureBytes;

    private EvaluationReceipt(String runId, String candidateAgentId, String evaluatorId,
            String rubricVersion, String artifactSha256, String evidenceSha256,
            double taskScore, long issuedAtEpochMillis, byte[] signatureBytes) {
        this.runId = requireText(runId, "runId");
        this.candidateAgentId = requireText(candidateAgentId, "candidateAgentId");
        this.evaluatorId = requireText(evaluatorId, "evaluatorId");
        this.rubricVersion = requireText(rubricVersion, "rubricVersion");
        this.artifactSha256 = requireSha256(artifactSha256, "artifactSha256");
        this.evidenceSha256 = requireSha256(evidenceSha256, "evidenceSha256");
        if (candidateAgentId.equals(evaluatorId)) {
            throw new IllegalArgumentException("Candidate and evaluator must be separate principals");
        }
        if (!Double.isFinite(taskScore) || taskScore < 0.0 || taskScore > 1.0) {
            throw new IllegalArgumentException("taskScore must be finite and in [0, 1]");
        }
        if (issuedAtEpochMillis <= 0L) {
            throw new IllegalArgumentException("issuedAtEpochMillis must be positive");
        }
        Objects.requireNonNull(signatureBytes, "signatureBytes");
        if (signatureBytes.length == 0) {
            throw new IllegalArgumentException("signatureBytes must not be empty");
        }
        this.taskScore = taskScore;
        this.issuedAtEpochMillis = issuedAtEpochMillis;
        this.signatureBytes = signatureBytes.clone();
    }

    /**
     * Called by the isolated evaluator service, not by the candidate agent.
     * The private key must be held outside the agent's execution environment.
     */
    public static EvaluationReceipt sign(String runId, String candidateAgentId,
            String evaluatorId, String rubricVersion, String artifactSha256,
            String evidenceSha256, double taskScore, long issuedAtEpochMillis,
            PrivateKey evaluatorPrivateKey) throws GeneralSecurityException {
        Objects.requireNonNull(evaluatorPrivateKey, "evaluatorPrivateKey");
        if (!"RSA".equalsIgnoreCase(evaluatorPrivateKey.getAlgorithm())) {
            throw new IllegalArgumentException("Evaluator key must be an RSA private key");
        }
        // Validate all receipt fields before signing.
        EvaluationReceipt unsigned = new EvaluationReceipt(runId, candidateAgentId,
                evaluatorId, rubricVersion, artifactSha256, evidenceSha256,
                taskScore, issuedAtEpochMillis, new byte[] { 1 });
        Signature signer = Signature.getInstance(SIGNATURE_ALGORITHM);
        signer.initSign(evaluatorPrivateKey);
        signer.update(unsigned.canonicalPayload());
        byte[] signed = signer.sign();
        return new EvaluationReceipt(runId, candidateAgentId, evaluatorId,
                rubricVersion, artifactSha256, evidenceSha256,
                taskScore, issuedAtEpochMillis, signed);
    }

    /**
     * Restores a receipt from an external, versioned storage format.
     * Call verify(...) against a trusted evaluator key before using its score.
     */
    public static EvaluationReceipt restore(String runId, String candidateAgentId,
            String evaluatorId, String rubricVersion, String artifactSha256,
            String evidenceSha256, double taskScore, long issuedAtEpochMillis,
            byte[] signatureBytes) {
        return new EvaluationReceipt(runId, candidateAgentId, evaluatorId,
                rubricVersion, artifactSha256, evidenceSha256,
                taskScore, issuedAtEpochMillis, signatureBytes);
    }

    /**
     * Verifies principal separation, expected run metadata and the signature.
     * The supplied public key must come from an independently trusted key registry.
     */
    public boolean verify(PublicKey trustedEvaluatorKey, String expectedEvaluatorId,
            String expectedCandidateAgentId, String expectedRubricVersion,
            String expectedArtifactSha256) throws GeneralSecurityException {
        Objects.requireNonNull(trustedEvaluatorKey, "trustedEvaluatorKey");
        if (!"RSA".equalsIgnoreCase(trustedEvaluatorKey.getAlgorithm())) {
            return false;
        }
        if (!evaluatorId.equals(expectedEvaluatorId)
                || !candidateAgentId.equals(expectedCandidateAgentId)
                || candidateAgentId.equals(evaluatorId)
                || !rubricVersion.equals(expectedRubricVersion)
                || !artifactSha256.equals(requireSha256(expectedArtifactSha256,
                        "expectedArtifactSha256"))) {
            return false;
        }
        Signature verifier = Signature.getInstance(SIGNATURE_ALGORITHM);
        verifier.initVerify(trustedEvaluatorKey);
        verifier.update(canonicalPayload());
        return verifier.verify(signatureBytes);
    }

    private byte[] canonicalPayload() throws GeneralSecurityException {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeInt(FORMAT_VERSION);
            writeUtf8(out, runId);
            writeUtf8(out, candidateAgentId);
            writeUtf8(out, evaluatorId);
            writeUtf8(out, rubricVersion);
            writeUtf8(out, artifactSha256);
            writeUtf8(out, evidenceSha256);
            out.writeLong(Double.doubleToLongBits(taskScore));
            out.writeLong(issuedAtEpochMillis);
            out.flush();
            return bytes.toByteArray();
        } catch (IOException impossibleForMemoryStream) {
            throw new GeneralSecurityException("Could not encode canonical receipt", impossibleForMemoryStream);
        }
    }

    private static void writeUtf8(DataOutputStream out, String value) throws IOException {
        byte[] encoded = value.getBytes(StandardCharsets.UTF_8);
        out.writeInt(encoded.length);
        out.write(encoded);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static String requireSha256(String value, String name) {
        if (value == null || !value.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException(name + " must be 64 lowercase hexadecimal characters");
        }
        return value;
    }

    public String getRunId() { return runId; }
    public String getCandidateAgentId() { return candidateAgentId; }
    public String getEvaluatorId() { return evaluatorId; }
    public String getRubricVersion() { return rubricVersion; }
    public String getArtifactSha256() { return artifactSha256; }
    public String getEvidenceSha256() { return evidenceSha256; }
    public double getTaskScore() { return taskScore; }
    public long getIssuedAtEpochMillis() { return issuedAtEpochMillis; }

    /** Encoded signature for durable JSON or database storage. */
    public String getSignatureBase64() {
        return Base64.getEncoder().encodeToString(signatureBytes);
    }

    /** A receipt is not a trusted score until verify(...) succeeds. */
    @Override
    public String toString() {
        return "EvaluationReceipt{runId='" + runId + "', candidateAgentId='"
                + candidateAgentId + "', evaluatorId='" + evaluatorId
                + "', rubricVersion='" + rubricVersion + "', taskScore="
                + taskScore + ", signed=true}";
    }
}
