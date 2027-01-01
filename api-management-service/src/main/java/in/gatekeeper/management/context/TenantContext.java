package in.gatekeeper.management.context;

import in.gatekeeper.management.entity.Organization;
import in.gatekeeper.management.enums.OrganizationStatus;
import in.gatekeeper.management.exception.AuthenticationFailedException;
import in.gatekeeper.management.exception.AuthorizationFailedException;
import in.gatekeeper.management.exception.ResourceNotFoundException;
import in.gatekeeper.management.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TenantContext {
    private final OrganizationRepository organizationRepository;
    public Organization getOrganization(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new AuthenticationFailedException("Tenant identity is missing login again");
        }
        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organization");
        if(organizationId == null) {
            throw new AuthenticationFailedException("Tenant identity is missing login again");
        }
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(()-> new ResourceNotFoundException("Organization not found"));
        if(organization.getStatus() != OrganizationStatus.ACTIVE) {
            throw new AuthorizationFailedException("The organization is not active");
        }

        return organization;
    }
}
