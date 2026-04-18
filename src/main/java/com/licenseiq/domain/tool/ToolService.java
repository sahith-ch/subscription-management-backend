package com.licenseiq.domain.tool;

import com.licenseiq.common.Audited;
import com.licenseiq.common.ResourceNotFoundException;
import com.licenseiq.domain.license.License;
import com.licenseiq.domain.license.LicenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// ── DTO ──────────────────────────────────────────────────────────────────────

// ── Service ──────────────────────────────────────────────────────────────────

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ToolService {

    private final ToolRepository    toolRepository;
    private final LicenseRepository licenseRepository;

    List<ToolDTO.Response> findAll() {
        System.out.println("called final");

        return toolRepository.findAll().stream()
                .map(t -> {
                    try {
                        System.out.println("Processing: " + t.getName());

                        int assigned = assignedCount(t.getId());
                        System.out.println("Assigned: " + assigned);

                        return ToolDTO.Response.from(t, assigned);

                    } catch (Exception e) {
                        System.out.println("FAILED for tool: " + t.getId());
                        e.printStackTrace();
                        throw e;
                    }
                })
                .collect(Collectors.toList());

    }

    ToolDTO.Response findById(UUID id) {
        Tool t = toolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tool", id));
        return ToolDTO.Response.from(t, assignedCount(id));
    }


    @Transactional
    @Audited(action = "Tool created", type = "INFO")
    ToolDTO.Response create(ToolDTO.CreateRequest req) {
        Tool tool = Tool.builder()
                .name(req.getName()).abbr(req.getAbbr().toUpperCase())
                .totalSeats(req.getTotalSeats()).costMonthly(req.getCostMonthly())
                .renewalDate(req.getRenewalDate()).websiteUrl(req.getWebsiteUrl())
                .status(Tool.ToolStatus.ACTIVE)
                .build();
        return ToolDTO.Response.from(toolRepository.save(tool), 0);
    }

    @Transactional
    @Audited(action = "Tool updated", type = "INFO")
    ToolDTO.Response update(UUID id, ToolDTO.UpdateRequest req) {
        Tool tool = toolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tool", id));
        if (req.getName()        != null) tool.setName(req.getName());
        if (req.getTotalSeats()  != null) tool.setTotalSeats(req.getTotalSeats());
        if (req.getCostMonthly() != null) tool.setCostMonthly(req.getCostMonthly());
        if (req.getRenewalDate() != null) tool.setRenewalDate(req.getRenewalDate());
        if (req.getWebsiteUrl()  != null) tool.setWebsiteUrl(req.getWebsiteUrl());
        if (req.getStatus()      != null) tool.setStatus(req.getStatus());
        return ToolDTO.Response.from(toolRepository.save(tool), assignedCount(id));
    }

    @Transactional
    @Audited(action = "Tool deleted", type = "DANGER")
    void delete(UUID id) {
        if (!toolRepository.existsById(id)) throw new ResourceNotFoundException("Tool", id);
        toolRepository.deleteById(id);
    }

    private int assignedCount(UUID toolId) {
        return licenseRepository.countByToolIdAndStatus(toolId, License.LicenseStatus.ACTIVE);
    }
}

// ── Controller ───────────────────────────────────────────────────────────────

