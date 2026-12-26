package org.emat.service.impl;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.config.EndpointRolePolicyCacheConfig;
import org.emat.dto.EndpointRolePolicyResponse;
import org.emat.entity.EndpointRolePolicy;
import org.emat.repository.EndpointRolePolicyRepository;
import org.emat.service.EndpointRolePolicyBootstrapService;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EndpointRolePolicyBootstrapServiceImpl implements EndpointRolePolicyBootstrapService {

    private final EndpointRolePolicyRepository repository;
    private final CacheManager cacheManager;

    /** Policies that must exist in the DB. Missing ones are inserted automatically on startup. */
    private static final Map<String, String> DEFAULT_POLICIES = Map.of(
            "additionalBudgetRead",        "SIDBI_HO_MAKER,SIDBI_HO_CHECKER",
            "additionalBudgetCreate",      "SIDBI_HO_MAKER",
            "additionalBudgetUpdate",      "SIDBI_HO_MAKER",
            "additionalBudgetStageUpdate", "SIDBI_HO_MAKER,SIDBI_HO_CHECKER",
            "additionalBudgetDelete",      "SIDBI_HO_MAKER,SIDBI_HO_CHECKER"
    );

    private static final Map<String, String> DEFAULT_POLICY_DESCRIPTIONS = Map.of(
            "additionalBudgetRead",        "View IA additional budget records",
            "additionalBudgetCreate",      "Create IA additional budget record",
            "additionalBudgetUpdate",      "Update IA additional budget record",
            "additionalBudgetStageUpdate", "Move IA additional budget to next workflow stage (approve/reject)",
            "additionalBudgetDelete",      "Delete IA additional budget record"
    );

    @Override
    @PostConstruct
    @Transactional
    public void preloadPolicies() {
        seedMissingPolicies();

        Cache cache =
                cacheManager.getCache(EndpointRolePolicyCacheConfig.ENDPOINT_ROLE_POLICY_CACHE);
        if (cache == null) {
            log.warn("Endpoint role policy cache is not available");
            return;
        }

        repository
                .findAll()
                .forEach(
                        policy -> {
                            EndpointRolePolicyResponse response =
                                    new EndpointRolePolicyResponse(
                                            policy.getPolicyKey(),
                                            policy.getRolesCsv() == null
                                                            || policy.getRolesCsv().isBlank()
                                                    ? List.of()
                                                    : java.util.Arrays.stream(
                                                                    policy.getRolesCsv().split(","))
                                                            .map(String::trim)
                                                            .filter(role -> !role.isBlank())
                                                            .toList(),
                                            policy.getDescription(),
                                            policy.getUpdatedAt());
                            cache.put(policy.getPolicyKey(), response);
                            log.info(
                                    "Preloaded endpoint role policy into cache: {}",
                                    policy.getPolicyKey());
                        });
    }

    private void seedMissingPolicies() {
        DEFAULT_POLICIES.forEach((key, rolesCsv) -> {
            if (!repository.existsById(key)) {
                EndpointRolePolicy policy = EndpointRolePolicy.builder()
                        .policyKey(key)
                        .rolesCsv(rolesCsv)
                        .description(DEFAULT_POLICY_DESCRIPTIONS.get(key))
                        .updatedAt(LocalDateTime.now())
                        .build();
                repository.save(policy);
                log.info("Auto-seeded missing endpoint role policy: {}", key);
            }
        });
    }
}
