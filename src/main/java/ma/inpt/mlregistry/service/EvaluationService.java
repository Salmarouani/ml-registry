package ma.inpt.mlregistry.service;

import ma.inpt.mlregistry.dto.request.*;
import ma.inpt.mlregistry.dto.response.*;
import ma.inpt.mlregistry.exception.*;
import ma.inpt.mlregistry.mapper.RegistryMapper;
import ma.inpt.mlregistry.model.*;
import ma.inpt.mlregistry.repository.*;
import ma.inpt.mlregistry.util.ApiParams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class EvaluationService {
    private final EvaluationRepository evaluations;
    private final UserRepository users;
    private final MLModelRepository models;

    public EvaluationService(EvaluationRepository evaluations, UserRepository users, MLModelRepository models) {
        this.evaluations = evaluations;
        this.users = users;
        this.models = models;
    }

    public ListResponse<EvaluationResponse> list(int page, int limit) {
        return ApiParams.response(evaluations.findAll(ApiParams.pageable(page, limit, "publishDate")), RegistryMapper::evaluation);
    }

    public ListResponse<EvaluationResponse> byModel(UUID id, int page, int limit) {
        var pageable = ApiParams.pageable(page, limit, "publishDate");
        if (!models.existsById(id)) throw new ResourceNotFoundException("Model not found: " + id);
        return ApiParams.response(evaluations.findByModel_Id(id, pageable), RegistryMapper::evaluation);
    }

    public ListResponse<EvaluationResponse> byAuthor(UUID id, int page, int limit) {
        var pageable = ApiParams.pageable(page, limit, "publishDate");
        if (!users.existsById(id)) throw new ResourceNotFoundException("User not found: " + id);
        return ApiParams.response(evaluations.findByAuthor_Id(id, pageable), RegistryMapper::evaluation);
    }

    @Transactional
    public EvaluationResponse create(EvaluationCreateRequest r) {
        double value = r.value();
        boolean bounded = Set.of("accuracy", "f1", "auc").contains(r.metric());
        if (!Double.isFinite(value) || value < 0 || (bounded && value > 1))
            throw new BodyNotValidException("Invalid value for metric " + r.metric());
        User author = users.findById(r.author()).orElseThrow(() -> new BodyNotValidException("Author does not exist"));
        MLModel model = models.findById(r.model()).orElseThrow(() -> new BodyNotValidException("Model does not exist"));
        Evaluation evaluation = new Evaluation();
        evaluation.setMetric(r.metric());
        evaluation.setValue(value);
        evaluation.setDatasetName(r.datasetName());
        evaluation.setComment(r.comment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        return RegistryMapper.evaluation(evaluations.saveAndFlush(evaluation));
    }

    @Transactional
    public UUID delete(UUID id) {
        Evaluation e = evaluations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Evaluation not found: " + id));
        evaluations.delete(e);
        evaluations.flush();
        return id;
    }
}
