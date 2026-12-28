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
@Profile(AppProfile.SIMPLE)
public class SimpleRunner implements CommandLineRunner {

    private final TestDataService testDataService;
    private final RepositoryQueryService repositoryQueryService;
    public SimpleRunner(
            TestDataService testDataService,
            RepositoryQueryService repositoryQueryService
    ) {
        this.testDataService = testDataService;
        this.repositoryQueryService = repositoryQueryService;
    }

    @Override
    public void run(String... args) {
        testDataService.createTestData();

        runScenario("0. Spring Data derived query with no parameters", repositoryQueryService::scenario0_derivedDoctorQuery_NoParams);
        runScenario("1a. Spring Data derived query with String parameter", repositoryQueryService::scenario1_derivedDoctorQuery);
    }

    private void runScenario(String title, Supplier<? extends List<?>> scenario) {
        printHeader(title);
        scenario.get().forEach(System.out::println);
    }

    private void printHeader(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }
}
