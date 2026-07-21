package com.derpstack.hospital_management_system_backend.helper;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.repositories.BookingRecordTestsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestChildrenRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TestTreeBuilder {
    TestChildrenRepository testChildrenRepository;
    ParameterTreeBuilder parameterTreeBuilder;
    BookingRecordTestsRepository bookingRecordTestsRepository;

    public TestTreeNodeDTO buildTreeForSingleTest(Tests test, TestChildren mapping) {
        List<TestChildren> testChildrenMappings = testChildrenRepository.findTestChildrenByParent(test).stream().filter(x -> x.getActive() != null && x.getActive()).toList();
        List<TestChildren> children = testChildrenMappings.stream().sorted(Comparator.comparing(x -> x.getSerialNumber() == null ? null : x.getSerialNumber(), Comparator.nullsLast(Comparator.naturalOrder()))).filter(x -> x.getChild() != null).toList();
        List<TestTreeNodeDTO> childNodes = children.stream().map(x -> buildTreeForSingleTest(x.getChild(), x)).toList();
        List<TestParameterChildren> parametersMapping = testChildrenMappings.stream().filter(x -> x.getParameters() != null).toList().stream().map(TestChildren::getParameters).toList();
        List<TestTreeNodeDTO> parameterTreeNodeDTOS = parametersMapping.stream().map(x -> parameterTreeBuilder.buildTreeForSingleParameter(x.getChild(), null)).toList();
        return TestTreeNodeDTO.builder()
                .testChildMappingId(mapping == null ? null : mapping.getId())
                .mappingActive(mapping == null ? null : mapping.getActive())
                .testId(test.getId())
                .name(test.getServiceName())
                .children(childNodes)
                .parameters(parameterTreeNodeDTOS)
                .build();
    }

    public TestTreeNodeWithEntryDTO buildTreeForSingleTestForReportEntry(TestBookings testBooking, Tests test, List<ReportEntries> entries, List<ReportParameterEntries> parameterEntries,Tests topMostParent, Boolean allowHidden) {
        List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecordAndTest_Id(testBooking, test.getId());
        BookingRecordTests recordTest = recordTests.isEmpty() ? null : recordTests.getFirst();
        List<TestChildren> testChildrenMappings = testChildrenRepository.findTestChildrenByParent(test).stream().filter(x -> x.getActive() != null && x.getActive()).toList();
        List<Tests> children = testChildrenMappings.stream().filter(x -> x.getChild() != null).toList().stream().map(TestChildren::getChild).toList();

        List<TestTreeNodeWithEntryDTO> childNodes = children.stream().map(x -> this.buildTreeForSingleTestForReportEntry(testBooking, x, entries, parameterEntries, topMostParent, allowHidden))
                .toList();

        List<TestParameterChildren> parametersMapping = testChildrenMappings.stream().filter(x -> x.getParameters() != null).toList().stream().map(TestChildren::getParameters).toList();

        List<TestTreeNodeWithEntryDTO> parameterTreeNodeDTOS = parametersMapping.stream().map(x -> parameterTreeBuilder.buildTreeForSingleTestForEntry(test, x.getChild(), parameterEntries) ).toList();

        List<ReportEntries> selectiveEntries = entries.stream().filter(x -> {
            if ( Objects.equals(x.getTest().getId(), test.getId())) {
                if (allowHidden == null) {
                    return true;
                }
                else{
                    if (allowHidden) {
                        return true;
                    } else {
                        return !x.getHide();
                    }
                }
            } else {
                return false;
            }
//            return Objects.equals(x.getTest().getId(), test.getId()) && (allowHidden == null || x.getHide() == allowHidden);
        })
                .filter(x ->x.getTopMostParent().getId().equals(topMostParent.getId()))
                .toList();
        List<ReportParameterEntries> selectiveParameterEntries = parameterEntries.stream().filter(x -> {
            if ( Objects.equals(x.getParentTest().getId(), test.getId())) {
                if (allowHidden == null) {
                    return true;
                }
                else{
                    if (allowHidden) {
                        return true;
                    } else {
                        return !x.getHide();
                    }
                }
            } else {
                return false;
            }
//            return Objects.equals(x.getTest().getId(), test.getId()) && (allowHidden == null || x.getHide() == allowHidden);
        }).toList();

        return TestTreeNodeWithEntryDTO.builder()
                .id(recordTest == null ? null : recordTest.getId())
                .department(DepartmentMinimalInfoDTO.builder().id(test.getDepartment().getId()).name(test.getDepartment().getName()).build())
                .testId(test.getId())
                .name(test.getServiceName())
                .children(childNodes)
                .parameters(parameterTreeNodeDTOS)
                .reportEntries(childNodes.isEmpty()? selectiveEntries.stream().map(SingleReportEntryDTO::fromReportEntry).toList(): new ArrayList<>())
                .parametersEntries(parameterTreeNodeDTOS.isEmpty() ? selectiveParameterEntries.stream().map(SingleParameterReportEntryDTO::fromReportEntry).toList() : new ArrayList<>())
                .formatBasedReport(test.getFormatBasedReport())
                .build();
    }
}
