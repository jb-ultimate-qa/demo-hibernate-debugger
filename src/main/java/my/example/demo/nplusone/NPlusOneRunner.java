package my.example.demo.nplusone;

import my.example.demo.AppProfile;
import my.example.demo.nplusone.entity.LegacyRecord;
import my.example.demo.nplusone.service.NPlusOneScenarios;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile(AppProfile.N_PLUS_ONE)
public class NPlusOneRunner implements CommandLineRunner {

    private final NPlusOneScenarios scenarios;

    public NPlusOneRunner(NPlusOneScenarios scenarios) {
        this.scenarios = scenarios;
    }

    @Override
    public void run(String... args) {

        var authorId = scenarios.seedData();
        scenarios.scenario1_LazyManyToOne();
        scenarios.scenario1_LazyManyToOne_Fixed();

        scenarios.scenario2_EagerWithoutJoin();

        scenarios.scenario3_LazyOneToManyCollection();
        scenarios.scenario3_LazyOneToManyCollection_Fixed();

        scenarios.scenario4_ElementCollection();
        scenarios.scenario4_ElementCollection_Fixed();

        scenarios.scenario5_NestedAssociationChain();

        scenarios.scenario6_CascadeDeleteOrphanRemoval(authorId);

        scenario7_mergeWithoutBatching(scenarios);

        scenarios.scenario8_OptimisticLockUpdatesWithoutBatch();

        scenarios.scenario9_DtoProjectionThenLazyFetch();

        scenarios.scenario10_PaginationWithJoinFetchCollection();
    }

    void scenario7_mergeWithoutBatching(NPlusOneScenarios scenarios) {
        List<LegacyRecord> records = new ArrayList<>();
        for (long i = 1; i <= 10; i++) {
            LegacyRecord r = new LegacyRecord();
            r.setId(i);
            r.setName("Legacy #" + i);
            records.add(r);
        }
        scenarios.scenario7_MergeWithoutBatching(records);

        List<LegacyRecord> moreRecords = new ArrayList<>();
        for (long i = 11; i <= 20; i++) {
            LegacyRecord r = new LegacyRecord();
            r.setId(i);
            r.setName("Legacy #" + i);
            moreRecords.add(r);
        }
        scenarios.scenario7_MergeWithoutBatching_Fixed(moreRecords);
    }
}
