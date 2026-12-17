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
import java.time.LocalDate;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository users;
    private final MLModelRepository models;
    private final EvaluationRepository evaluations;

    public UserService(UserRepository users, MLModelRepository models, EvaluationRepository evaluations) {
        this.users = users;
        this.models = models;
        this.evaluations = evaluations;
    }

    public User findUser(UUID id) {
        return users.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("User not found: " + id));
    }

    public ListResponse<UserPreview> getAllUsers(int page, int limit) {
        return ApiParams.response(users.findAll(ApiParams.pageable(page, limit, "registerDate")), RegistryMapper::userPreview);
    }

    public UserResponse getUserById(UUID id) {
        return RegistryMapper.userFull(findUser(id));
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest r) {
        if (users.existsByEmail(r.email())) throw new BodyNotValidException("Email already exists");
        checkBirth(r.dateOfBirth());
        User u = new User();
        u.setTitle(r.title() == null ? "" : r.title());
        u.setFirstName(r.firstName());
        u.setLastName(r.lastName());
        u.setEmail(r.email());
        u.setOrganization(r.organization());
        u.setDateOfBirth(r.dateOfBirth());
        u.setPhone(r.phone());
        u.setPicture(r.picture());
        if (r.location() != null) u.setLocation(mergeLocation(null, r.location()));
        return RegistryMapper.userFull(users.saveAndFlush(u));
    }

    @Transactional
    public UserResponse updateUser(UUID id, UserUpdateRequest r) {
        User u = findUser(id);
        checkBirth(r.dateOfBirth());
        if (r.title() != null) u.setTitle(r.title());
        if (r.firstName() != null) {
            if (r.firstName().isBlank()) throw new BodyNotValidException("firstName cannot be blank");
            u.setFirstName(r.firstName());
        }
        if (r.lastName() != null) {
            if (r.lastName().isBlank()) throw new BodyNotValidException("lastName cannot be blank");
            u.setLastName(r.lastName());
        }
        if (r.organization() != null) u.setOrganization(r.organization());
        if (r.dateOfBirth() != null) u.setDateOfBirth(r.dateOfBirth());
        if (r.phone() != null) u.setPhone(r.phone());
        if (r.picture() != null) u.setPicture(r.picture());
        if (r.location() != null) u.setLocation(mergeLocation(u.getLocation(), r.location()));
        return RegistryMapper.userFull(users.saveAndFlush(u));
    }

    // Delete authored evaluations and evaluations on owned models before deleting the models and user.
    @Transactional
    public UUID deleteUser(UUID id) {
        User u = findUser(id);
        evaluations.deleteForUser(id);
        models.deleteAll(models.findByOwner_Id(id)); // ordinary ORM delete also removes model_tags
        models.flush();
        users.delete(u);
        users.flush();
        return id;
    }

    private void checkBirth(LocalDate birth) {
        if (birth != null && (birth.isBefore(LocalDate.of(1900, 1, 1)) || birth.isAfter(LocalDate.now())))
            throw new BodyNotValidException("dateOfBirth must be between 1900-01-01 and today");
    }

    private Location mergeLocation(Location location, LocationRequest r) {
        Location l = location == null ? new Location() : location;
        if (r.street() != null) l.setStreet(r.street());
        if (r.city() != null) l.setCity(r.city());
        if (r.state() != null) l.setState(r.state());
        if (r.country() != null) l.setCountry(r.country());
        if (r.timezone() != null) {
            String z = r.timezone();
            String[] parts = z.substring(1).split(":");
            int minutes = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            if (minutes > (z.charAt(0) == '-' ? 12 * 60 : 14 * 60))
                throw new BodyNotValidException("Timezone offset out of range");
            l.setTimezone(z);
        }
        return l;
    }
}
