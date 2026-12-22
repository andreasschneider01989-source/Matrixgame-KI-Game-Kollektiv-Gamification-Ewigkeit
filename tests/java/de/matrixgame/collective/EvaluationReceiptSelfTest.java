package de.matrixgame.collective;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.util.Arrays;

/** Dependency-free cryptographic tests for independent evaluator receipts. */
public final class EvaluationReceiptSelfTest {
    private EvaluationReceiptSelfTest() { }

    public static void main(String[] args) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair evaluatorKeys = generator.generateKeyPair();
        KeyPair otherKeys = generator.generateKeyPair();

        String artifactHash = sha256("compiled-and-tested-artifact");
        String evidenceHash = sha256("independent-evidence-bundle");
        EvaluationReceipt receipt = EvaluationReceipt.sign(
                "run-0001", "candidate-agent-7", "trusted-evaluator-A",
                "rubric-1.0", artifactHash, evidenceHash, 0.92,
                1_798_000_000_000L, evaluatorKeys.getPrivate());

        check(receipt.verify(evaluatorKeys.getPublic(), "trusted-evaluator-A",
                "candidate-agent-7", "rubric-1.0", artifactHash),
                "Valid signature and expected metadata should verify");

        check(!receipt.verify(otherKeys.getPublic(), "trusted-evaluator-A",
                "candidate-agent-7", "rubric-1.0", artifactHash),
                "A different public key must not verify the receipt");

        check(!receipt.verify(evaluatorKeys.getPublic(), "untrusted-evaluator",
                "candidate-agent-7", "rubric-1.0", artifactHash),
                "Evaluator identity must match the trusted principal");

        check(!receipt.verify(evaluatorKeys.getPublic(), "trusted-evaluator-A",
                "candidate-agent-7", "rubric-2.0", artifactHash),
                "Rubric version must match exactly");

        check(!receipt.verify(evaluatorKeys.getPublic(), "trusted-evaluator-A",
                "candidate-agent-7", "rubric-1.0", sha256("different-artifact")),
                "Artifact hash must match exactly");

        EvaluationReceipt tampered = EvaluationReceipt.restore(
                receipt.getRunId(), receipt.getCandidateAgentId(), receipt.getEvaluatorId(),
                receipt.getRubricVersion(), receipt.getArtifactSha256(),
                sha256("altered-evidence-bundle"), receipt.getTaskScore(),
                receipt.getIssuedAtEpochMillis(),
                java.util.Base64.getDecoder().decode(receipt.getSignatureBase64()));
        check(!tampered.verify(evaluatorKeys.getPublic(), "trusted-evaluator-A",
                "candidate-agent-7", "rubric-1.0", artifactHash),
                "Tampered evidence metadata must invalidate the signature");

        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                EvaluationReceipt.restore("run", "same-principal", "same-principal",
                        "rubric-1", artifactHash, evidenceHash, 0.5,
                        1_798_000_000_000L, new byte[] { 1 });
            }
        }, "Candidate and evaluator principal separation");

        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                EvaluationReceipt.restore("run", "candidate", "evaluator",
                        "rubric-1", artifactHash, evidenceHash, 1.1,
                        1_798_000_000_000L, new byte[] { 1 });
            }
        }, "Scores outside the declared range must be rejected");

        System.out.println("EvaluationReceiptSelfTest: 7 checks passed.");
    }

    private static String sha256(String text) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(text.getBytes(StandardCharsets.UTF_8));
        StringBuilder result = new StringBuilder(digest.length * 2);
        for (byte value : digest) {
            result.append(String.format("%02x", value & 0xff));
        }
        return result.toString();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            // Expected validation path.
        }
    }
}
