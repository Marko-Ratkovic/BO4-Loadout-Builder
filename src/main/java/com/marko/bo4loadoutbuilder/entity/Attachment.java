package com.marko.bo4loadoutbuilder.entity;

import com.marko.bo4loadoutbuilder.enums.AttachmentType;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "attachments")
@Getter
@Setter
@NoArgsConstructor
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttachmentType type = AttachmentType.ATTACHMENT;

    // most attachments cost 1, some cost 2
    @Min(1)
    @Column(nullable = false, columnDefinition = "integer default 1")
    private Integer cost = 1;

    // the "II" upgrades need this attachment equipped first
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requires_id")
    private Attachment requires;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String imagePath;
}
