package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.model.Evaluation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, UUID> {
    Page<Evaluation> findByModel_Id(UUID modelId, Pageable pageable);
    Page<Evaluation> findByAuthor_Id(UUID authorId, Pageable pageable);

    @Modifying
    @Query("delete from Evaluation e where e.author.id = :userId or e.model.id in (select m.id from MLModel m where m.owner.id = :userId)")
    int deleteForUser(@Param("userId") UUID userId);

    @Modifying
    @Query("delete from Evaluation e where e.model.id = :modelId")
    int deleteForModel(@Param("modelId") UUID modelId);
}
