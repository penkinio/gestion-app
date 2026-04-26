package com.gestion.abonnement.benchmark;

import com.gestion.abonnement.domain.aggregates.Abonnement;
import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class DomainBenchmarks {

    // --- Shared state ---

    private Abonnement abonnementMensuel;
    private Abonnement abonnementAnnuel;
    private Abonnement abonnementBiennal;
    private List<Abonnement> thousandAbonnements;

    @Setup(Level.Trial)
    public void setup() {
        LocalDate debut = LocalDate.of(2024, 1, 1);
        LocalDate fin   = LocalDate.of(2025, 1, 1);
        LocalDate prochain = LocalDate.of(2024, 2, 1);

        abonnementMensuel = Abonnement.reconstituer(
                UUID.randomUUID(), "AB-001", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "MENSUEL", debut, fin, prochain,
                new BigDecimal("99.99"), new BigDecimal("10.00"), true, 0);

        abonnementAnnuel = Abonnement.reconstituer(
                UUID.randomUUID(), "AB-002", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "ANNUEL", debut, fin, prochain,
                new BigDecimal("1200.00"), new BigDecimal("15.00"), true, 0);

        abonnementBiennal = Abonnement.reconstituer(
                UUID.randomUUID(), "AB-003", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "BIENNAL", debut, fin, prochain,
                new BigDecimal("2400.00"), new BigDecimal("20.00"), true, 0);

        thousandAbonnements = new ArrayList<>(1000);
        FrequenceFacturation[] freqs = FrequenceFacturation.values();
        for (int i = 0; i < 1000; i++) {
            FrequenceFacturation freq = freqs[i % 3];
            BigDecimal montant = new BigDecimal(100 + i);
            BigDecimal promo   = new BigDecimal(i % 30);
            thousandAbonnements.add(Abonnement.reconstituer(
                    UUID.randomUUID(), "AB-" + i, UUID.randomUUID(), UUID.randomUUID(),
                    "ACTIF", freq.name(), debut, fin, prochain, montant, promo, true, 0));
        }
    }

    // ── 1. facteurMRR per frequency ────────────────────────────────────────

    @Benchmark
    public BigDecimal facteurMRR_mensuel() {
        return FrequenceFacturation.MENSUEL.facteurMRR();
    }

    @Benchmark
    public BigDecimal facteurMRR_annuel() {
        return FrequenceFacturation.ANNUEL.facteurMRR();
    }

    @Benchmark
    public BigDecimal facteurMRR_biennal() {
        return FrequenceFacturation.BIENNAL.facteurMRR();
    }

    // ── 2. calculerMontantNet ──────────────────────────────────────────────

    @Benchmark
    public BigDecimal calculerMontantNet_mensuel() {
        return abonnementMensuel.calculerMontantNet();
    }

    // ── 3. calculerMRR ────────────────────────────────────────────────────

    @Benchmark
    public BigDecimal calculerMRR_mensuel() {
        return abonnementMensuel.calculerMRR();
    }

    @Benchmark
    public BigDecimal calculerMRR_annuel() {
        return abonnementAnnuel.calculerMRR();
    }

    @Benchmark
    public BigDecimal calculerMRR_biennal() {
        return abonnementBiennal.calculerMRR();
    }

    // ── 4. Batch MRR over 1 000 subscriptions ────────────────────────────

    @Benchmark
    public BigDecimal batchMRR_1000() {
        return thousandAbonnements.stream()
                .map(Abonnement::calculerMRR)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── 5. Abonnement reconstitution ──────────────────────────────────────

    @Benchmark
    public Abonnement reconstituer(Blackhole bh) {
        return Abonnement.reconstituer(
                UUID.randomUUID(), "AB-X", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "ANNUEL",
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1), LocalDate.of(2024, 2, 1),
                new BigDecimal("1200.00"), new BigDecimal("10.00"), true, 0);
    }

    // ── 6. Direct static MRR (no reconstitution) ──────────────────────────

    @Benchmark
    public BigDecimal directMRR_annuel() {
        return Abonnement.calculerMRR(
                new BigDecimal("1200.00"), new BigDecimal("10.00"), FrequenceFacturation.ANNUEL);
    }

    @Benchmark
    public BigDecimal batchDirectMRR_1000() {
        return thousandAbonnements.stream()
                .map(a -> Abonnement.calculerMRR(
                        a.getMontantPeriodicite(), a.getPromoPct(), a.getFrequence()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── Main entry point ──────────────────────────────────────────────────

    public static void main(String[] args) throws Exception {
        var opt = new OptionsBuilder()
                .include(DomainBenchmarks.class.getSimpleName())
                .build();
        new Runner(opt).run();
    }
}