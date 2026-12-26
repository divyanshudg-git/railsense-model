package com.divyanshu.jobtrack.application;

import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.divyanshu.jobtrack.user.UserRepository;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final JobApplicationRepository applications;
    private final UserRepository users;

    public ApplicationController(JobApplicationRepository applications, UserRepository users) {
        this.applications = applications; this.users = users;
    }

    public record ApplicationRequest(@NotBlank @Size(max = 160) String company,
                                     @NotBlank @Size(max = 160) String roleTitle,
                                     @NotNull JobApplication.Status status,
                                     @Size(max = 2048) String jobUrl,
                                     @Size(max = 4000) String notes,
                                     @NotNull LocalDate appliedAt) {}
    public record ApplicationResponse(UUID id, String company, String roleTitle, JobApplication.Status status,
                                      String jobUrl, String notes, LocalDate appliedAt) {
        static ApplicationResponse from(JobApplication row) {
            return new ApplicationResponse(row.getId(), row.getCompany(), row.getRoleTitle(), row.getStatus(),
                    row.getJobUrl(), row.getNotes(), row.getAppliedAt());
        }
    }
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages, boolean hasNext) {}

    @GetMapping
    public PageResponse<ApplicationResponse> list(Authentication auth,
            @RequestParam(required = false) JobApplication.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "appliedAt,desc") String sort) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be non-negative and size must be 1..100");
        Sort order = switch (sort) {
            case "appliedAt,asc" -> Sort.by("appliedAt").ascending().and(Sort.by("id").ascending());
            case "company,asc" -> Sort.by("company").ascending().and(Sort.by("id").ascending());
            case "company,desc" -> Sort.by("company").descending().and(Sort.by("id").ascending());
            default -> Sort.by("appliedAt").descending().and(Sort.by("id").ascending());
        };
        UUID userId = userId(auth);
        Pageable request = PageRequest.of(page, size, order);
        Page<JobApplication> results = status == null
                ? applications.findAllByUser_Id(userId, request)
                : applications.findAllByUser_IdAndStatus(userId, status, request);
        Page<ApplicationResponse> mapped = results.map(ApplicationResponse::from);
        return new PageResponse<>(mapped.getContent(), mapped.getNumber(), mapped.getSize(), mapped.getTotalElements(),
                mapped.getTotalPages(), mapped.hasNext());
    }

    @PostMapping
    public ApplicationResponse create(Authentication auth, @Valid @RequestBody ApplicationRequest request) {
        var user = users.findById(userId(auth)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        var saved = applications.save(new JobApplication(user, clean(request.company()), clean(request.roleTitle()),
                request.status(), cleanNullable(request.jobUrl()), cleanNullable(request.notes()), request.appliedAt()));
        return ApplicationResponse.from(saved);
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(Authentication auth, @PathVariable UUID id) {
        return ApplicationResponse.from(owned(auth, id));
    }

    @PutMapping("/{id}")
    public ApplicationResponse update(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ApplicationRequest request) {
        var row = owned(auth, id);
        row.update(clean(request.company()), clean(request.roleTitle()), request.status(), cleanNullable(request.jobUrl()),
                cleanNullable(request.notes()), request.appliedAt());
        return ApplicationResponse.from(applications.save(row));
    }

    @DeleteMapping("/{id}")
    public void delete(Authentication auth, @PathVariable UUID id) {
        applications.delete(owned(auth, id));
    }

    private JobApplication owned(Authentication auth, UUID id) {
        return applications.findByIdAndUser_Id(id, userId(auth))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }
    private UUID userId(Authentication auth) { return UUID.fromString(auth.getName()); }
    private String clean(String value) { return value.trim(); }
    private String cleanNullable(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
