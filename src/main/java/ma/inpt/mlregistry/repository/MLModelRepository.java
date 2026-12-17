package ma.inpt.mlregistry.repository;

import ma.inpt.mlregistry.model.MLModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.*;

public interface MLModelRepository extends JpaRepository<MLModel, UUID> {
    Page<MLModel> findByOwner_Id(UUID ownerId, Pageable pageable);
    List<MLModel> findByOwner_Id(UUID ownerId);

    @Query(value = "select distinct m from MLModel m join m.tags t where t = :tag",
           countQuery = "select count(distinct m.id) from MLModel m join m.tags t where t = :tag")
    Page<MLModel> findByTag(@Param("tag") String tag, Pageable pageable);

    @Query("select distinct t from MLModel m join m.tags t order by t")
    List<String> findAllTags();
}
