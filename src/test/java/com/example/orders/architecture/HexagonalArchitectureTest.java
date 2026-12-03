package com.example.orders.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.data.repository.Repository;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * 🛡️ EL GUARDIÁN DE LA ARQUITECTURA.
 *
 * <p>En un solo módulo Maven, nada impide que alguien importe JPA dentro del dominio "por prisa".
 * Estos tests lo impiden: si alguien rompe la regla de dependencias, el build FALLA y el mensaje
 * explica por qué. Son documentación ejecutable de la arquitectura.</p>
 *
 * <pre>
 *   infrastructure ──▶ application ──▶ domain
 *          └────────────────────────────▲
 *   (las flechas = "puede depender de"; nunca al revés)
 * </pre>
 */
@AnalyzeClasses(packages = "com.example.orders", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    private static final String DOMAIN = "com.example.orders.domain..";
    private static final String APPLICATION = "com.example.orders.application..";
    private static final String INFRASTRUCTURE = "com.example.orders.infrastructure..";

    // ─────────────────────────── 1. La regla de dependencia ───────────────────────────

    /**
     * Valida la dirección de las dependencias entre capas: infrastructure puede usar application y domain;
     * application solo puede ser usada por infrastructure; domain solo por application e infrastructure.
     * Nadie puede depender de infrastructure.
     */
    @ArchTest
    static final ArchRule dependencies_point_inwards = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Domain").definedBy(DOMAIN)
            .layer("Application").definedBy(APPLICATION)
            .layer("Infrastructure").definedBy(INFRASTRUCTURE)
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure")
            .because("las dependencias del código siempre apuntan hacia el núcleo (Dependency Rule)");

    // ─────────────────────────── 2. Pureza del núcleo ───────────────────────────

    /**
     * Valida que las clases del dominio no importen Spring, JPA (jakarta/javax), Hibernate ni Jackson.
     */
    @ArchTest
    static final ArchRule domain_is_framework_free = noClasses()
            .that().resideInAPackage(DOMAIN)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..", "javax..", "org.hibernate..",
                    "com.fasterxml.jackson..", "tools.jackson..")
            .because("el dominio es Java puro: no conoce frameworks, bases de datos ni HTTP");

    /**
     * El "contrato híbrido": la capa de aplicación puede usar de Spring SOLO @Service y @Transactional.
     * En la rama 'nucleo-puro' esta regla se endurece: cero Spring en la aplicación.
     */
    @ArchTest
    static final ArchRule application_only_uses_spring_stereotypes_and_transactions = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat(resideInAPackage("org.springframework..")
                    .and(not(resideInAnyPackage(
                            "org.springframework.stereotype..",
                            "org.springframework.transaction.annotation.."))))
            .because("versión híbrida: de Spring, la aplicación solo puede usar @Service y @Transactional");

    /**
     * Valida que la capa de aplicación no importe clases de persistencia (JPA, Hibernate)
     * ni de web (servlet, validación).
     */
    @ArchTest
    static final ArchRule application_knows_nothing_about_persistence_or_web = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "jakarta.persistence..", "org.hibernate..", "jakarta.servlet..", "jakarta.validation..")
            .because("los casos de uso no saben si los llama HTTP ni dónde se guardan los datos");

    // ─────────────────────────── 3. Puertos ───────────────────────────

    /**
     * Valida que las clases en application.port.in cuyo nombre termina en "UseCase" sean interfaces.
     */
    @ArchTest
    static final ArchRule input_ports_are_interfaces = classes()
            .that().resideInAPackage("..application.port.in..")
            .and().haveSimpleNameEndingWith("UseCase")
            .should().beInterfaces()
            .because("un puerto de entrada es un contrato, no una implementación");

    /**
     * Valida que todas las clases en application.port.out sean interfaces (contratos que implementa la infraestructura).
     */
    @ArchTest
    static final ArchRule output_ports_are_interfaces = classes()
            .that().resideInAPackage("..application.port.out..")
            .should().beInterfaces()
            .because("un puerto de salida es un contrato que implementa la infraestructura");

    /**
     * Valida que cada clase en application.service implemente una interfaz cuyo nombre termina en "UseCase".
     */
    @ArchTest
    static final ArchRule services_implement_use_cases = classes()
            .that().resideInAPackage("..application.service..")
            .should().implement(simpleNameEndingWith("UseCase"))
            .because("cada servicio de aplicación implementa un puerto de entrada");

    // ─────────────────────────── 4. Adaptadores ───────────────────────────

    /**
     * Valida que los adaptadores de entrada (controllers, CLI) no dependan de los de salida:
     * deben pasar siempre por los casos de uso.
     */
    @ArchTest
    static final ArchRule driving_adapters_do_not_know_driven_adapters = noClasses()
            .that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat().resideInAPackage("..adapter.out..")
            .because("el controller habla con los casos de uso, nunca directamente con la base de datos");

    /**
     * Valida que los adaptadores de salida no dependan de los de entrada.
     */
    @ArchTest
    static final ArchRule driven_adapters_do_not_know_driving_adapters = noClasses()
            .that().resideInAPackage("..adapter.out..")
            .should().dependOnClassesThat().resideInAPackage("..adapter.in..")
            .because("los adaptadores de salida no saben quién inició la petición");

    /**
     * Valida que solo el paquete adapter.out.persistence use interfaces de Spring Data (Repository).
     */
    @ArchTest
    static final ArchRule spring_data_repositories_stay_inside_persistence_adapter = noClasses()
            .that().resideOutsideOfPackage("..adapter.out.persistence..")
            .should().dependOnClassesThat().areAssignableTo(Repository.class)
            .because("los repositorios de Spring Data son un detalle del adaptador de persistencia");
}
