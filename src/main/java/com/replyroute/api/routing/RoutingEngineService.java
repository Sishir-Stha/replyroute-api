package com.replyroute.api.routing;

import com.replyroute.api.dto.RoutingDtos;
import com.replyroute.api.entity.Department;
import com.replyroute.api.entity.RoutingRule;
import com.replyroute.api.enums.Priority;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.RoutingRuleRepository;
import com.replyroute.api.util.StringListCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoutingEngineService {
    private final RoutingRuleRepository routingRuleRepository;
    private final DepartmentRepository departmentRepository;

    public RoutingDtos.RoutingDecisionDto route(UUID companyId, String message, String inquiryType, String channel) {
        var text = normalize(String.join(" ",
                valueOrBlank(message),
                valueOrBlank(inquiryType),
                valueOrBlank(channel)
        ));

        var matches = routingRuleRepository.findByCompanyIdAndActiveTrueOrderBySortOrderAsc(companyId).stream()
                .map(rule -> new RuleMatch(rule, matchedKeywords(text, rule)))
                .filter(match -> !match.matchedKeywords().isEmpty())
                .sorted(matchComparator())
                .toList();

        if (matches.isEmpty()) {
            var admin = departmentRepository.findByCompanyIdAndNameIgnoreCase(companyId, "Admin")
                    .orElseThrow(() -> new NotFoundException("Admin department not found"));
            return new RoutingDtos.RoutingDecisionDto(
                    admin.getId(),
                    admin.getName(),
                    Priority.LOW,
                    null,
                    "No Matching Rule",
                    List.of(),
                    30,
                    "No configured keyword matched this message.",
                    "Admin should review and assign the inquiry manually."
            );
        }

        var best = matches.getFirst();
        var rule = best.rule();
        var department = departmentRepository.findById(rule.getTargetDepartmentId())
                .orElseThrow(() -> new NotFoundException("Target department not found"));
        return new RoutingDtos.RoutingDecisionDto(
                department.getId(),
                department.getName(),
                rule.getPriority(),
                rule.getId(),
                rule.getName(),
                best.matchedKeywords(),
                confidence(best.matchedKeywords()),
                rule.getRoutingReason() == null || rule.getRoutingReason().isBlank()
                        ? "Message contains keywords for " + department.getName() + "."
                        : rule.getRoutingReason(),
                rule.getNextAction() == null || rule.getNextAction().isBlank()
                        ? department.getName() + " should review and respond."
                        : rule.getNextAction()
        );
    }

    private Comparator<RuleMatch> matchComparator() {
        return Comparator
                .comparingInt((RuleMatch match) -> match.matchedKeywords().size()).reversed()
                .thenComparing((RuleMatch match) -> priorityRank(match.rule().getPriority()), Comparator.reverseOrder())
                .thenComparingInt(match -> match.rule().getSortOrder());
    }

    private List<String> matchedKeywords(String text, RoutingRule rule) {
        return StringListCodec.decode(rule.getKeywords()).stream()
                .filter(keyword -> text.contains(normalize(keyword)))
                .toList();
    }

    private int confidence(List<String> keywords) {
        if (keywords.isEmpty()) {
            return 30;
        }
        var longest = keywords.stream().mapToInt(String::length).max().orElse(0);
        return Math.min(98, 68 + keywords.size() * 9 + Math.min(12, longest / 2));
    }

    private int priorityRank(Priority priority) {
        return switch (priority) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
            case URGENT -> 4;
        };
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    private String valueOrBlank(String value) {
        return value == null ? "" : value;
    }

    private record RuleMatch(RoutingRule rule, List<String> matchedKeywords) {
    }
}
