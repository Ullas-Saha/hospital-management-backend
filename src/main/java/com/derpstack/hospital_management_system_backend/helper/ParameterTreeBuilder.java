package com.derpstack.hospital_management_system_backend.helper;

import com.derpstack.hospital_management_system_backend.dto.SingleParameterReportEntryDTO;
import com.derpstack.hospital_management_system_backend.dto.TestTreeNodeDTO;
import com.derpstack.hospital_management_system_backend.dto.TestTreeNodeWithEntryDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.repositories.ParameterChildrenRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ParameterTreeBuilder {
    ParameterChildrenRepository parameterChildrenRepository;
    public TestTreeNodeDTO buildTreeForSingleParameter(Parameters parameter, ParameterChildren mapping) {
        List<ParameterChildren> testChildrenMappings = parameterChildrenRepository.findParameterChildrenByParent(parameter);
        List<TestTreeNodeDTO> childNodes = testChildrenMappings.stream().map(x -> buildTreeForSingleParameter(x.getChild(), x)).toList();
        return TestTreeNodeDTO.builder()
                .testId(parameter.getId())
                .name(parameter.getParameterName())
                .testChildMappingId(mapping == null ? null : mapping.getId())
                .mappingActive(mapping == null ? null : mapping.getActive())
                .children(childNodes)
                .build();
    }

    public TestTreeNodeWithEntryDTO buildTreeForSingleTestForEntry(Tests parentTestId,Parameters parameter, List<ReportParameterEntries> entries) {
        List<ParameterChildren> testChildrenMappings = parameterChildrenRepository.findParameterChildrenByParent(parameter);
        List<Parameters> children = testChildrenMappings.stream().map(ParameterChildren::getChild).toList();
        List<TestTreeNodeWithEntryDTO> childNodes = children.stream().map(x ->  this.buildTreeForSingleTestForEntry(parentTestId, x, entries)).toList();
        List<ReportParameterEntries> selectiveEntries = entries.stream().filter(x -> x.getParameter().getId().equals(parameter.getId())).toList();
        return TestTreeNodeWithEntryDTO.builder()
                .testId(parameter.getId())
                .name(parameter.getParameterName())
                .parametersEntries(selectiveEntries.stream().map(SingleParameterReportEntryDTO::fromReportEntry).toList())
                .children(childNodes)
                .formatValue(parentTestId.getReportTemplate())
                .formatBasedReport(parentTestId.getFormatBasedReport())
                .build();
    }
}
