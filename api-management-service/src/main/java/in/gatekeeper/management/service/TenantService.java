package in.gatekeeper.management.service;

import in.gatekeeper.management.dto.tenant.TenantAdminRequest;
import in.gatekeeper.management.dto.tenant.TenantAdminResponse;
import in.gatekeeper.management.entity.ManagementUser;
import in.gatekeeper.management.entity.Organization;
import in.gatekeeper.management.entity.Role;
import in.gatekeeper.management.enums.OrganizationStatus;
import in.gatekeeper.management.exception.ConflictException;
import in.gatekeeper.management.exception.ResourceNotFoundException;
import in.gatekeeper.management.repository.ManagementUserRepository;
import in.gatekeeper.management.repository.OrganizationRepository;
import in.gatekeeper.management.repository.RoleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AuditService auditService;

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, @Valid TenantAdminRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = organizationRepository.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        if (managementUserRepository.existsByOrganizationId(organizationId)) {
            throw new ConflictException("This organization already has a tenant administrator");
        }

        if (managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new RuntimeException("TENANT_ADMIN role is missing"));

        ManagementUser user = new ManagementUser();
        user.setOrganization(organization);
        user.setRole(role);
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());
        managementUserRepository.save(user);

        auditService.record(organization, "CREATE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(),
                startedAt, "Tenant administrator created");

        return TenantAdminResponse.from(user);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        return TenantAdminResponse.from(getTenantAdminEntity(organizationId));
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, @Valid TenantAdminRequest request) {
        long startedAt = System.nanoTime();

        ManagementUser user = getTenantAdminEntity(organizationId);

        if (!user.getUsername().equals(request.getUsername())
                && managementUserRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists");
        }

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(request.isEnabled());

        auditService.record(user.getOrganization(), "UPDATE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(), startedAt,
                "Tenant administrator updated");
        return TenantAdminResponse.from(user);
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        ManagementUser user = getTenantAdminEntity(organizationId);

        auditService.record(user.getOrganization(), "DELETE_TENANT_ADMIN",
                "MANAGEMENT_USER", user.getId().toString(), startedAt,
                "Tenant administrator deleted");

        managementUserRepository.delete(user);
    }

    private ManagementUser getTenantAdminEntity(Long organizationId) {

        organizationRepository.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Organization not found"));

        return managementUserRepository
                .findByOrganizationId(organizationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Tenant administrator not found"));
    }
}
