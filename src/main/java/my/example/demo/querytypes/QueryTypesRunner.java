package my.example.demo.querytypes;

import jakarta.persistence.Tuple;
import my.example.demo.AppProfile;
import my.example.demo.querytypes.service.EntityManagerQueryService;
import my.example.demo.querytypes.service.HibernateQueryService;
import my.example.demo.querytypes.service.RepositoryQueryService;
import my.example.demo.querytypes.service.TestDataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;

@Component
@Profile(AppProfile.QUERY_TYPE)
public class QueryTypesRunner implements CommandLineRunner {

    private final TestDataService testDataService;
    private final RepositoryQueryService repositoryQueryService;
    private final EntityManagerQueryService entityManagerQueryService;
    private final HibernateQueryService hibernateQueryService;

    public QueryTypesRunner(
            TestDataService testDataService,
            RepositoryQueryService repositoryQueryService,
            EntityManagerQueryService entityManagerQueryService,
            HibernateQueryService hibernateQueryService
    ) {
        this.testDataService = testDataService;
        this.repositoryQueryService = repositoryQueryService;
        this.entityManagerQueryService = entityManagerQueryService;
        this.hibernateQueryService = hibernateQueryService;
    }

    @Override
    public void run(String... args) {
        testDataService.createTestData();

        runScenario("1a. Spring Data derived query with String parameter", repositoryQueryService::scenario1_derivedDoctorQuery);
        runScenario("1b. Spring Data derived query with List parameter", repositoryQueryService::scenario1_derivedDoctorQuery_ListParameter);
        runScenario("1c. Spring Data derived query with empty List parameter", repositoryQueryService::scenario1_derivedDoctorQuery_EmptyListParameter);
        runScenario("2a. Spring Data derived query with enum and date range", repositoryQueryService::scenario2_derivedVisitQueryWithEnumAndRange);
        runScenario("2b. Spring Data derived query with enum and date range", repositoryQueryService::scenario2_derivedVisitQueryWithEnum);
        runScenario("2c. Spring Data derived query with enum and date range", repositoryQueryService::scenario2_derivedVisitQueryWithDate);
        runScenario("3. Spring Data EntityGraph query", repositoryQueryService::scenario3_entityGraphQuery);
        runScenario("4. Spring Data @Query + named @Param", repositoryQueryService::scenario4_repositoryJpqlQuery);
        runScenario("5. Spring Data native query: @Query(nativeQuery = true)", repositoryQueryService::scenario5_repositoryNativeQuery);
        runScenario("6. Spring Data named JPQL query: @NamedQuery + @Query(name = '')", repositoryQueryService::scenario6_repositoryNamedQuery);
        runScenario("7. Spring Data named native query: @NamedNativeQuery + @Query(name = '', nativeQuery = true)", repositoryQueryService::scenario7_repositoryNamedNativeQuery);
        runScenario("8a. Spring Data Specification", repositoryQueryService::scenario8_specificationQuery);
        runScenario("8b. Spring Data Specification", repositoryQueryService::scenario8_specificationQuery1);
        runScenario("8c. Spring Data Specification", repositoryQueryService::scenario8_specificationQuery2);
        runUpdateScenario("9. Spring Data bulk update", repositoryQueryService::scenario9_repositoryBulkUpdateQuery);

        runScenario("10. EntityManager JPQL with positional parameter", entityManagerQueryService::scenario10_entityManagerJpqlPositionalParameter);
        runScenario("11. EntityManager named native query", entityManagerQueryService::scenario11_entityManagerNamedQuery);
        runScenario("12. EntityManager native SQL", entityManagerQueryService::scenario12_entityManagerNativeQuery);
        runTupleScenario("13. EntityManager tuple projection", entityManagerQueryService::scenario13_entityManagerTupleProjection);
        runScenario("14a. JPA Criteria API - 3 params", entityManagerQueryService::scenario14_jpaCriteriaQuery);
        runScenario("14b. JPA Criteria API - 1 param with inline value", entityManagerQueryService::scenario14_jpaCriteriaQuery2);
        runScenario("14c. JPA Criteria API - 1 named param", entityManagerQueryService::scenario14_jpaCriteriaQuery3);
        runScenario("14d. JPA Criteria API - 1 unnamed param", entityManagerQueryService::scenario14_jpaCriteriaQuery4);

        runScenario("15. Hibernate SelectionQuery", hibernateQueryService::scenario15_hibernateSelectionQuery);
        runUpdateScenario("16. Hibernate MutationQuery", hibernateQueryService::scenario16_hibernateMutationQuery);
        runScenario("17. Hibernate NativeQuery", hibernateQueryService::scenario17_hibernateNativeQuery);
        runScenario("18. Hibernate StatelessSession", hibernateQueryService::scenario18_statelessSessionHqlQuery);
    }

    private void runScenario(String title, Supplier<? extends List<?>> scenario) {
        printHeader(title);
        scenario.get().forEach(System.out::println);
    }

    private void runUpdateScenario(String title, Supplier<Integer> scenario) {
        printHeader(title);
        System.out.println("Updated rows: " + scenario.get());
    }

    private void runTupleScenario(String title, Supplier<List<Tuple>> scenario) {
        printHeader(title);
        scenario.get().forEach(tuple -> System.out.printf(
                "specialization=%s, visitCount=%s%n",
                tuple.get("specialization"),
                tuple.get("visitCount")
        ));
    }

    private void printHeader(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }
}
