package com.example.jobpilot.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
public class SkillExtractorTest {
    private final SkillExtractor ex = new SkillExtractor(List.of(
            "# a comment", "",
            "Java", "JavaScript|js", "Spring Boot|springboot", "Kubernetes|k8s",
            "C++|cpp", "C#|csharp", "Machine Learning", "Golang",
            "Microsoft Excel|ms excel", "Node.js|nodejs|node js"));

    @Test void findsSkillsInOrderOfFirstAppearance() {
        assertEquals(List.of("Spring Boot", "Java"), ex.extract("Experience with Spring Boot and Java"));
    }

    @Test void aliasMapsToCanonicalName() {
        assertEquals(List.of("Kubernetes"), ex.extract("We run everything on k8s"));
    }

    @Test void symbolsInSkillNamesSurvive() {
        assertEquals(List.of("C++", "C#"), ex.extract("C++ and C# developer"));
    }

    @Test void javaIsNotFoundInsideJavaScript() {
        assertEquals(List.of("JavaScript"), ex.extract("javascript only"));
    }

    @Test
    void longestPhraseWins() {
        assertEquals(List.of("Machine Learning"), ex.extract("machine learning engineer"));
    }

    @Test void dottedNamesMatch() {
        assertEquals(List.of("Node.js"), ex.extract("Node.js backend"));
    }

    @Test void everydayWordsDoNotMatch() {
        assertTrue(ex.extract("We go to excel at work").isEmpty());
    }

    @Test void duplicatesAreRemovedAndCaseIsIgnored() {
        assertEquals(List.of("Java"), ex.extract("Java java JAVA"));
    }

    @Test void nullAndBlankGiveEmptyList() {
        assertTrue(ex.extract(null).isEmpty());
        assertTrue(ex.extract("   ").isEmpty());
    }

    @Test void conflictingAliasesFailFast() {
        assertThrows(IllegalArgumentException.class,
                () -> new SkillExtractor(List.of("Java|js", "JavaScript|js")));
    }
}
