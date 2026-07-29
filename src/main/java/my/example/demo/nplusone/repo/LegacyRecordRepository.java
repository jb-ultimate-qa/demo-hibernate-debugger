package my.example.demo.nplusone.repo;

import my.example.demo.nplusone.entity.LegacyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyRecordRepository extends JpaRepository<LegacyRecord, Long> {
}
