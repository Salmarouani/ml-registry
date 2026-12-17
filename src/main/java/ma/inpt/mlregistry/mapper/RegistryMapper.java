package ma.inpt.mlregistry.mapper;

import ma.inpt.mlregistry.dto.response.*;
import ma.inpt.mlregistry.model.*;
import java.util.List;

public final class RegistryMapper {
    private RegistryMapper() {}

    public static UserPreview userPreview(User u) {
        return new UserPreview(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture());
    }

    public static UserResponse userFull(User u) {
        Location l = u.getLocation();
        LocationResponse location = l == null ? null : new LocationResponse(
                l.getStreet(), l.getCity(), l.getState(), l.getCountry(), l.getTimezone());
        return new UserResponse(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getEmail(),
                u.getOrganization(), u.getDateOfBirth(), u.getRegisterDate(), u.getPhone(), u.getPicture(), location);
    }

    private static String preview(String s) {
        if (s == null) return null;
        int count = s.codePointCount(0, s.length());
        return count <= 50 ? s : s.substring(0, s.offsetByCodePoints(0, 50));
    }

    public static ModelPreview modelPreview(MLModel m) {
        return new ModelPreview(m.getId(), m.getName(), preview(m.getDescription()), m.getFramework(),
                m.getVersion(), m.getDownloads(), List.copyOf(m.getTags()), m.getPublishDate(), userPreview(m.getOwner()));
    }

    public static ModelResponse modelFull(MLModel m) {
        return new ModelResponse(m.getId(), m.getName(), m.getDescription(), m.getFramework(), m.getVersion(),
                m.getArtifactUrl(), m.getDownloads(), List.copyOf(m.getTags()), m.getPublishDate(), userPreview(m.getOwner()));
    }

    public static EvaluationResponse evaluation(Evaluation e) {
        return new EvaluationResponse(e.getId(), e.getMetric(), e.getValue(), e.getDatasetName(), e.getComment(),
                userPreview(e.getAuthor()), e.getModel().getId(), e.getPublishDate());
    }
}
