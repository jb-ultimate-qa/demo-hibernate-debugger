package my.example.demo;

import my.example.demo.nplusone.entity.LegacyRecord;
import my.example.demo.nplusone.service.NPlusOneScenarios;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NPlusOneTests {
    @Autowired
    private NPlusOneScenarios scenarios;

    @Test
    @Order(1)
    void scenario1_lazyManyToOne() {
        scenarios.seedData();
        scenarios.scenario1_LazyManyToOne();
        scenarios.scenario1_LazyManyToOne_Fixed();
    }

    @Test
    @Order(2)
    void scenario2_eagerWithoutJoin() {
        scenarios.seedData();
        scenarios.scenario2_EagerWithoutJoin();
    }

    @Test
    @Order(3)
    void scenario3_lazyOneToManyCollection() {
        scenarios.seedData();
        scenarios.scenario3_LazyOneToManyCollection();
        scenarios.scenario3_LazyOneToManyCollection_Fixed();
    }

    @Test
    @Order(4)
    void scenario4_elementCollection() {
        scenarios.seedData();
        scenarios.scenario4_ElementCollection();
        scenarios.scenario4_ElementCollection_Fixed();
    }

    @Test
    @Order(5)
    void scenario5_nestedAssociationChain() {
        scenarios.seedData();
        scenarios.scenario5_NestedAssociationChain();
    }

    @Test
    @Order(6)
    void scenario6_cascadeDeleteOrphanRemoval() {
        var seededAuthorId = scenarios.seedData();
        scenarios.scenario6_CascadeDeleteOrphanRemoval(seededAuthorId);
    }

    @Test
    @Order(7)
    void scenario7_mergeWithoutBatching() {
        scenarios.seedData();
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

    @Test
    @Order(8)
    void scenario8_optimisticLockUpdatesWithoutBatch() {
        scenarios.seedData();
        scenarios.scenario8_OptimisticLockUpdatesWithoutBatch();
    }

    @Test
    @Order(9)
    void scenario9_dtoProjectionThenLazyFetch() {
        scenarios.seedData();
        scenarios.scenario9_DtoProjectionThenLazyFetch();
    }

    @Test
    @Order(10)
    void scenario10_paginationWithJoinFetchCollection() {
        scenarios.seedData();
        scenarios.scenario10_PaginationWithJoinFetchCollection();
    }
}
