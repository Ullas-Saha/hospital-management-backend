package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.PatientExplanatoryNotes;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientExplanatoryNoteDTO {
    Integer id;
    String note;
    Boolean active;

    public static PatientExplanatoryNoteDTO fromPatientExplanatoryNotes(PatientExplanatoryNotes note) {
        return PatientExplanatoryNoteDTO.builder()
                .id(note.getId())
                .note(note.getNote())
                .active(note.getActive())
                .build();
    }
}
