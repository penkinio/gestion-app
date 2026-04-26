package com.gestion.abonnement.benchmark;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.OptionsBuilder;

/**
 * Run with: mvn test -Dtest=BenchmarkRunner -Dbenchmark=true -pl abonnement/service
 */
@EnabledIfSystemProperty(named = "benchmark", matches = "true")
class BenchmarkRunner {

    @Test
    void runBenchmarks() throws Exception {
        var opt = new OptionsBuilder()
                .include(DomainBenchmarks.class.getName())
                .warmupIterations(3)
                .measurementIterations(5)
                .forks(1)
                .resultFormat(ResultFormatType.TEXT)
                .result("target/jmh-results.txt")
                .build();
        new Runner(opt).run();
    }

    @Test
    void profileStackBatchMRR() throws Exception {
        var opt = new OptionsBuilder()
                .include(DomainBenchmarks.class.getName() + ".batchMRR_1000")
                .warmupIterations(2)
                .measurementIterations(3)
                .forks(1)
                .addProfiler("stack")
                .resultFormat(ResultFormatType.TEXT)
                .result("target/jmh-stack-profile.txt")
                .build();
        new Runner(opt).run();
    }

    @Test
    void profileGcBatchMRR() throws Exception {
        var opt = new OptionsBuilder()
                .include(DomainBenchmarks.class.getName() + ".(batchMRR_1000|reconstituer|facteurMRR)")
                .warmupIterations(2)
                .measurementIterations(3)
                .forks(1)
                .addProfiler("gc")
                .resultFormat(ResultFormatType.TEXT)
                .result("target/jmh-gc-profile.txt")
                .build();
        new Runner(opt).run();
    }
}